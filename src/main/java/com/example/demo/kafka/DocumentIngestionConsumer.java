package com.example.demo.kafka;

import com.example.demo.kafka.event.DocumentIngestionEvent;
import com.example.demo.service.ingestion.DocumentIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DocumentIngestionConsumer {

    private final DocumentIngestionService documentIngestionService;

    @KafkaListener(
            topics = DocumentIngestionProducer.TOPIC,
            groupId = "private-search-ingestion")
    public void consume(DocumentIngestionEvent event) {
        documentIngestionService.process(event);
    }
}
