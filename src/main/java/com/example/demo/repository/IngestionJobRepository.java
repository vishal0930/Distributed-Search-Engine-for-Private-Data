package com.example.demo.repository;

import com.example.demo.domain.entity.IngestionJob;
import com.example.demo.domain.entity.IngestionJobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngestionJobRepository
        extends JpaRepository<IngestionJob, UUID> {

    List<IngestionJob> findByDocumentId(UUID documentId);

    List<IngestionJob> findByStatus(IngestionJobStatus status);

    Optional<IngestionJob> findTopByDocumentIdOrderByStartedAtDesc(
            UUID documentId);

    Optional<IngestionJob> findTopByDocumentIdAndTenantIdOrderByStartedAtDesc(
            UUID documentId,
            UUID tenantId);

    List<IngestionJob> findByTenantIdOrderByStartedAtDesc(UUID tenantId);
}
