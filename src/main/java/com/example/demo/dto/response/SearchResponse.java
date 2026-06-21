package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class SearchResponse {

    private List<SearchResult> results;
    private Integer totalHits;
    private Long latencyMs;
    private Boolean cacheHit;
}
