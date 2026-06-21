package com.example.demo.kafka;

import com.example.demo.kafka.event.DocumentIngestionEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class DocumentIngestionProducer {

    public static final String TOPIC = "document-ingestion";

    private final KafkaTemplate<String, DocumentIngestionEvent> kafkaTemplate;

    public void publish(DocumentIngestionEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event.getDocumentId(), event)
                    .get(2, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Kafka publish interrupted", ex);
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Kafka publish failed", ex);
        }
    }
}
