package com.example.demo.kafka.event;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentIngestionEvent {

    private String documentId;
    private String tenantId;
    private String filePath;
}
