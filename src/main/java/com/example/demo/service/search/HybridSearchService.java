package com.example.demo.service.search;

import com.example.demo.dto.request.SearchRequest;
import com.example.demo.dto.response.HybridSearchResponse;
import com.example.demo.dto.response.SearchResponse;
import com.example.demo.dto.response.VectorSearchResponse;
import com.example.demo.security.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HybridSearchService {

    private final KeywordSearchService keywordSearchService;
    private final VectorSearchService vectorSearchService;

    public HybridSearchResponse search(
            String query,
            int topK) {

        String tenantId =
                TenantContextHolder.getTenantId();

        SearchRequest request =
                SearchRequest.builder()
                        .query(query)
                        .topK(topK)
                        .build();

        SearchResponse keywordResponse =
                keywordSearchService.search(
                        request
                );

        VectorSearchResponse vectorResponse =
                vectorSearchService.search(
                        tenantId,
                        query,
                        topK
                );

        return HybridSearchResponse.builder()
                .keywordResults(
                        keywordResponse.getResults()
                )
                .vectorResults(
                        vectorResponse
                )
                .totalHits(
                        keywordResponse.getTotalHits()
                                + vectorResponse.getTotalHits()
                )
                .build();
    }
}
