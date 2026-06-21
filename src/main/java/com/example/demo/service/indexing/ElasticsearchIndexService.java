package com.example.demo.service.indexing;

import com.example.demo.domain.entity.DocumentChunk;
import com.example.demo.dto.response.SearchResult;
import com.example.demo.elasticsearch.document.ChunkDocument;
import com.example.demo.util.TenantIndexNames;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ElasticsearchIndexService {

    private final ElasticsearchOperations elasticsearchOperations;

    public void indexChunk(String tenantId, DocumentChunk chunk) {

        IndexCoordinates index =
                IndexCoordinates.of(TenantIndexNames.docsIndex(tenantId));

        createIndexIfNeeded(index);

        elasticsearchOperations.save(toChunkDocument(tenantId, chunk), index);
    }

    public List<SearchResult> search(
            String tenantId,
            String query,
            int topK) {

        IndexCoordinates index =
                IndexCoordinates.of(TenantIndexNames.docsIndex(tenantId));

        if (!elasticsearchOperations.indexOps(index).exists()) {
            return List.of();
        }

        CriteriaQuery criteriaQuery =
                new CriteriaQuery(new Criteria("text").matches(query));
        criteriaQuery.setMaxResults(topK);

        return elasticsearchOperations
                .search(criteriaQuery, ChunkDocument.class, index)
                .stream()
                .map(this::toSearchResult)
                .toList();
    }

    private void createIndexIfNeeded(IndexCoordinates index) {

        var indexOps = elasticsearchOperations.indexOps(index);

        if (!indexOps.exists()) {
            indexOps.create();
            indexOps.putMapping(ChunkDocument.class);
        }
    }

    private ChunkDocument toChunkDocument(
            String tenantId,
            DocumentChunk chunk) {

        return ChunkDocument.builder()
                .id(chunk.getId().toString())
                .tenantId(tenantId)
                .documentId(chunk.getDocument().getId().toString())
                .originalFilename(
                        chunk.getDocument().getOriginalFilename())
                .chunkIndex(chunk.getChunkIndex())
                .text(chunk.getText())
                .pageNumber(chunk.getPageNumber())
                .tokenCount(chunk.getTokenCount())
                .createdAt(chunk.getCreatedAt())
                .build();
    }

    private SearchResult toSearchResult(
            SearchHit<ChunkDocument> hit) {

        ChunkDocument document = hit.getContent();

        return SearchResult.builder()
                .chunkId(document.getId())
                .documentId(document.getDocumentId())
                .originalFilename(document.getOriginalFilename())
                .chunkIndex(document.getChunkIndex())
                .pageNumber(document.getPageNumber())
                .chunkText(document.getText())
                .score((double) hit.getScore())
                .build();
    }
}
