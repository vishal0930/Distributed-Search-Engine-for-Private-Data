package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VectorSearchResult {

    private String chunkId;
    private String text;
    private double score;
}
