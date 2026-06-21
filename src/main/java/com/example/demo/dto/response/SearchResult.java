package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchResult {

    private String chunkId;
    private String documentId;
    private String originalFilename;
    private Integer chunkIndex;
    private Integer pageNumber;
    private String chunkText;
    private Double score;
}
