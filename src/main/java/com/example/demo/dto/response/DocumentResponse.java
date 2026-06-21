package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DocumentResponse {

    private String documentId;
    private String originalFilename;
    private String contentType;
    private Long fileSizeBytes;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime indexedAt;
}
