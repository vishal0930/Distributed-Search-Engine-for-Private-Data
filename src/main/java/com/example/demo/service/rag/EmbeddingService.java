package com.example.demo.service.rag;

import com.example.demo.dto.request.OllamaEmbeddingRequest;
import com.example.demo.dto.response.OllamaEmbeddingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmbeddingService {

    private final RestTemplate restTemplate;

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/embeddings";

    public List<Float> generateEmbedding(String text) {

        OllamaEmbeddingRequest request =
                OllamaEmbeddingRequest.builder()
                        .model("nomic-embed-text")
                        .prompt(text)
                        .build();

        OllamaEmbeddingResponse response =
                restTemplate.postForObject(
                        OLLAMA_URL,
                        request,
                        OllamaEmbeddingResponse.class
                );

        if (response == null ||
                response.getEmbedding() == null) {

            throw new RuntimeException(
                    "Failed to generate embedding");
        }

        return response.getEmbedding();
    }
}