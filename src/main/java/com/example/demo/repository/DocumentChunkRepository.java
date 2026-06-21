package com.example.demo.repository;

import com.example.demo.domain.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface DocumentChunkRepository
        extends JpaRepository<DocumentChunk, UUID> {

    List<DocumentChunk> findByDocumentIdOrderByChunkIndex(UUID documentId);

    @Query("""
            select chunk
            from DocumentChunk chunk
            join fetch chunk.document document
            where chunk.tenant.id = :tenantId
            order by chunk.createdAt desc
            """)
    List<DocumentChunk> findTenantChunks(
            @Param("tenantId") UUID tenantId);
}
