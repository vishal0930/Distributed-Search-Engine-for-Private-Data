package com.example.demo.controller;

import com.example.demo.service.rag.EmbeddingService;
import com.example.demo.service.rag.QdrantService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class QdrantTestController {

    private final QdrantService qdrantService;
    private final EmbeddingService embeddingService;

    @GetMapping("/qdrant-test")
    public String test() {

        qdrantService.createCollection(
                "test_collection",
                768
        );

        return "Collection created";
    }
        @GetMapping("/qdrant-insert-test")

        public String insertTest() {

            List<Float> embedding =
                    embeddingService.generateEmbedding(
                            "hello qdrant");

            qdrantService.upsertVector(
                    "test_collection",
                    UUID.randomUUID().toString(),
                    embedding,
                    "hello qdrant"
            );

            return "Vector inserted";
        }


}
