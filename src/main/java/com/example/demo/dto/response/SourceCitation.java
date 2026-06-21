package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SourceCitation {

    private String documentName;

    private String chunkId;

    private Double score;
}