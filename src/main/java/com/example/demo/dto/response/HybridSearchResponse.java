package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class HybridSearchResponse {

    private List<SearchResult> keywordResults;

    private VectorSearchResponse vectorResults;

    private int totalHits;
}