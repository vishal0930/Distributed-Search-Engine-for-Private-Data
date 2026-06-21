package com.example.demo.service.rag;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QdrantService {

    private final RestTemplate restTemplate;

    private static final String QDRANT_URL =
            "http://localhost:6333";

    public void createCollection(
            String collectionName,
            int vectorSize) {

        String url =
                QDRANT_URL +
                        "/collections/" +
                        collectionName;

        Map<String, Object> body =
                Map.of(
                        "vectors",
                        Map.of(
                                "size",
                                vectorSize,
                                "distance",
                                "Cosine"
                        )
                );

        restTemplate.put(url, body);
    }

    public void upsertVector(
            String collectionName,
            String pointId,
            List<Float> embedding,
            String chunkText) {

        String url =
                QDRANT_URL +
                        "/collections/" +
                        collectionName +
                        "/points";

        Map<String, Object> point =
                Map.of(
                        "id", pointId,
                        "vector", embedding,
                        "payload",
                        Map.of(
                                "text",
                                chunkText
                        )
                );

        Map<String, Object> body =
                Map.of(
                        "points",
                        List.of(point)
                );

        restTemplate.put(url, body);

    }
    public String search(
            String collectionName,
            List<Float> embedding,
            int limit) {

        String url =
                QDRANT_URL +
                        "/collections/" +
                        collectionName +
                        "/points/search";

        Map<String, Object> body =
                Map.of(
                        "vector", embedding,
                        "limit", limit,
                        "with_payload", true
                );

        return restTemplate.postForObject(
                url,
                body,
                String.class
        );
    }
}