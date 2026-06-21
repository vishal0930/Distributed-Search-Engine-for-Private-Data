package com.example.demo.service.ingestion;

import com.example.demo.domain.entity.Document;
import com.example.demo.domain.entity.DocumentChunk;
import com.example.demo.domain.entity.DocumentStatus;
import com.example.demo.domain.entity.IngestionJob;
import com.example.demo.domain.entity.IngestionJobStatus;
import com.example.demo.kafka.DocumentIngestionProducer;
import com.example.demo.kafka.event.DocumentIngestionEvent;
import com.example.demo.repository.DocumentChunkRepository;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.IngestionJobRepository;
import com.example.demo.service.indexing.ElasticsearchIndexService;
import com.example.demo.service.rag.EmbeddingService;
import com.example.demo.service.rag.QdrantService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIngestionService {

    private static final Logger log =
            LoggerFactory.getLogger(DocumentIngestionService.class);

    private final DocumentRepository documentRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final IngestionJobRepository ingestionJobRepository;
    private final TikaParsingService tikaParsingService;
    private final ChunkingService chunkingService;
    private final ElasticsearchIndexService elasticsearchIndexService;
    private final DocumentIngestionProducer documentIngestionProducer;
    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;
    @Transactional
    public void startIngestion(
            Document document,
            String tenantId,
            String filePath) {

        IngestionJob job = IngestionJob.builder()
                .id(UUID.randomUUID())
                .document(document)
                .tenant(document.getTenant())
                .status(IngestionJobStatus.QUEUED)
                .startedAt(LocalDateTime.now())
                .build();

        ingestionJobRepository.save(job);

        DocumentIngestionEvent event = DocumentIngestionEvent.builder()
                .documentId(document.getId().toString())
                .tenantId(tenantId)
                .filePath(filePath)
                .build();

        try {
            documentIngestionProducer.publish(event);
        } catch (Exception ex) {
            log.warn(
                    "Kafka publish failed, processing document locally",
                    ex);
            process(event);
        }
    }

    @Transactional
    public void process(DocumentIngestionEvent event) {

        UUID documentId = UUID.fromString(event.getDocumentId());
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Document not found: " + event.getDocumentId()));

        IngestionJob job = ingestionJobRepository
                .findTopByDocumentIdOrderByStartedAtDesc(documentId)
                .orElseGet(() -> ingestionJobRepository.save(
                        IngestionJob.builder()
                                .id(UUID.randomUUID())
                                .document(document)
                                .tenant(document.getTenant())
                                .status(IngestionJobStatus.QUEUED)
                                .startedAt(LocalDateTime.now())
                                .build()));

        try {
            document.setStatus(DocumentStatus.PROCESSING);
            documentRepository.save(document);

            job.setStatus(IngestionJobStatus.RUNNING);
            ingestionJobRepository.save(job);

            String text = tikaParsingService.parse(
                    Path.of(event.getFilePath()));

            List<String> chunks = chunkingService.chunk(text);
            String collectionName =
                    "tenant_" + event.getTenantId();

            try {
                qdrantService.createCollection(
                        collectionName,
                        768
                );
            } catch (Exception ignored) {
            }
            for (int i = 0; i < chunks.size(); i++) {

                String chunkText = chunks.get(i);

                DocumentChunk chunk =
                        documentChunkRepository.save(
                                DocumentChunk.builder()
                                        .id(UUID.randomUUID())
                                        .document(document)
                                        .tenant(document.getTenant())
                                        .chunkIndex(i)
                                        .text(chunkText)
                                        .tokenCount(
                                                chunkingService
                                                        .estimateTokenCount(
                                                                chunkText))
                                        .createdAt(LocalDateTime.now())
                                        .build());

                List<Float> embedding =
                        embeddingService.generateEmbedding(
                                chunkText);

                qdrantService.upsertVector(
                        collectionName,
                        chunk.getId().toString(),
                        embedding,
                        chunkText
                );

                log.info(
                        "Chunk {} embedding dimension={}",
                        i,
                        embedding.size());

                try {
                    elasticsearchIndexService.indexChunk(
                            event.getTenantId(),
                            chunk);
                } catch (Exception ex) {
                    log.warn(
                            "Elasticsearch indexing skipped for chunk {}",
                            chunk.getId(),
                            ex);
                }
            }

            document.setStatus(DocumentStatus.INDEXED);
            document.setIndexedAt(LocalDateTime.now());
            documentRepository.save(document);

            job.setStatus(IngestionJobStatus.DONE);
            job.setCompletedAt(LocalDateTime.now());
            ingestionJobRepository.save(job);

        } catch (Exception ex) {
            document.setStatus(DocumentStatus.FAILED);
            documentRepository.save(document);

            job.setStatus(IngestionJobStatus.FAILED);
            job.setCompletedAt(LocalDateTime.now());
            job.setErrorMessage(ex.getMessage());
            ingestionJobRepository.save(job);

            throw new IllegalStateException(
                    "Document ingestion failed", ex);
        }
    }
}
