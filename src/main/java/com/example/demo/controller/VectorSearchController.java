package com.example.demo.controller;

import com.example.demo.dto.response.VectorSearchResponse;
import com.example.demo.security.TenantContextHolder;
import com.example.demo.service.search.VectorSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/search")
public class VectorSearchController {

    private final VectorSearchService vectorSearchService;

    @PostMapping("/vector")
    public VectorSearchResponse search(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {

        String tenantId =
                TenantContextHolder.getTenantId();

        return vectorSearchService.search(
                tenantId,
                query,
                topK
        );
    }
}