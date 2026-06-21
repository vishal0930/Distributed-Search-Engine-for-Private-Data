package com.example.demo.controller;

import com.example.demo.domain.entity.IngestionJob;
import com.example.demo.dto.response.IngestionJobResponse;
import com.example.demo.repository.IngestionJobRepository;
import com.example.demo.security.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/jobs")
@RequiredArgsConstructor
public class IngestionJobController {

    private final IngestionJobRepository ingestionJobRepository;

    @GetMapping
    public List<IngestionJobResponse> listJobs() {

        UUID tenantId =
                UUID.fromString(TenantContextHolder.getTenantId());

        return ingestionJobRepository
                .findByTenantIdOrderByStartedAtDesc(tenantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private IngestionJobResponse toResponse(IngestionJob job) {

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
