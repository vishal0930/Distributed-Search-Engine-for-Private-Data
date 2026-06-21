package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentStatusResponse {

    private String documentId;
    private String documentStatus;
    private IngestionJobResponse latestJob;
}
