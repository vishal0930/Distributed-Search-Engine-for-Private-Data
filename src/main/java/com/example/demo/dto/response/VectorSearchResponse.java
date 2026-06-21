package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class VectorSearchResponse {

    private List<VectorSearchResult> results;
    private int totalHits;
}