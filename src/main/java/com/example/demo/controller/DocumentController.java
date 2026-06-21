package com.example.demo.controller;

import com.example.demo.domain.entity.Document;
import com.example.demo.domain.entity.DocumentStatus;
import com.example.demo.domain.entity.IngestionJob;
import com.example.demo.dto.response.DocumentResponse;
import com.example.demo.dto.response.DocumentStatusResponse;
import com.example.demo.dto.response.DocumentUploadResponse;
import com.example.demo.dto.response.IngestionJobResponse;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.IngestionJobRepository;
import com.example.demo.repository.TenantRepository;
import com.example.demo.security.TenantContextHolder;
import com.example.demo.service.ingestion.DocumentIngestionService;
import com.example.demo.service.ingestion.LocalDocumentStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentRepository documentRepository;
    private final IngestionJobRepository ingestionJobRepository;
    private final TenantRepository tenantRepository;
    private final DocumentIngestionService ingestionService;
    private final LocalDocumentStorageService localDocumentStorageService;

    @GetMapping
    public List<DocumentResponse> listDocuments() {

        UUID tenantId = currentTenantId();

        return documentRepository
                .findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream()
                .map(this::toDocumentResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public DocumentResponse getDocument(@PathVariable UUID id) {

        return toDocumentResponse(findTenantDocument(id));
    }

    @GetMapping("/{id}/status")
    public DocumentStatusResponse getDocumentStatus(
            @PathVariable UUID id) {

        UUID tenantId = currentTenantId();
        Document document = findTenantDocument(id);

        IngestionJobResponse latestJob = ingestionJobRepository
                .findTopByDocumentIdAndTenantIdOrderByStartedAtDesc(
                        id,
                        tenantId)
                .map(this::toIngestionJobResponse)
                .orElse(null);

        return DocumentStatusResponse.builder()
                .documentId(document.getId().toString())
                .documentStatus(document.getStatus().name())
                .latestJob(latestJob)
                .build();
    }

    @PostMapping("/upload")
    public DocumentUploadResponse upload(
            @RequestParam MultipartFile file) throws Exception {

        String tenantId =
                TenantContextHolder.getTenantId();

        Document document =
                Document.builder()
                        .id(UUID.randomUUID())
                        .tenant(tenantRepository.getReferenceById(
                                UUID.fromString(tenantId)))
                        .originalFilename(
                                file.getOriginalFilename())
                        .contentType(
                                file.getContentType())
                        .fileSizeBytes(
                                file.getSize())
                        .status(DocumentStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build();

        documentRepository.save(document);

        String filePath = localDocumentStorageService.store(
                document.getId(),
                file);

        ingestionService.startIngestion(
                document,
                tenantId,
                filePath);

        return DocumentUploadResponse.builder()
                .documentId(
                        document.getId().toString())
                .status("PROCESSING")
                .message(
                        "Document queued for indexing")
                .build();
    }

    private UUID currentTenantId() {
        return UUID.fromString(TenantContextHolder.getTenantId());
    }

    private Document findTenantDocument(UUID id) {

        return documentRepository
                .findByIdAndTenantId(id, currentTenantId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Document not found"));
    }

    private DocumentResponse toDocumentResponse(Document document) {

        return DocumentResponse.builder()
                .documentId(document.getId().toString())
                .originalFilename(document.getOriginalFilename())
                .contentType(document.getContentType())
                .fileSizeBytes(document.getFileSizeBytes())
                .status(document.getStatus().name())
                .createdAt(document.getCreatedAt())
                .indexedAt(document.getIndexedAt())
                .build();
    }

    private IngestionJobResponse toIngestionJobResponse(
            IngestionJob job) {

        return IngestionJobResponse.builder()
                .jobId(job.getId().toString())
                .documentId(job.getDocument().getId().toString())
                .status(job.getStatus().name())
                .startedAt(job.getStartedAt())
                .completedAt(job.getCompletedAt())
                .errorMessage(job.getErrorMessage())
                .build();
    }
}
