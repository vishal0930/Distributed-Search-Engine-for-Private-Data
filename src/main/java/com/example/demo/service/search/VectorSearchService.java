package com.example.demo.service.search;

import com.example.demo.dto.response.VectorSearchResponse;
import com.example.demo.dto.response.VectorSearchResult;
import com.example.demo.service.rag.EmbeddingService;
import com.example.demo.service.rag.QdrantService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.example.demo.dto.response.QdrantSearchResponse;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VectorSearchService {

    private final EmbeddingService embeddingService;
    private final QdrantService qdrantService;
    private final ObjectMapper objectMapper;
    public VectorSearchResponse search(
            String tenantId,
            String query,
            int topK) {

        List<Float> embedding =
                embeddingService.generateEmbedding(
                        query);

        String rawResponse =
                qdrantService.search(
                        "tenant_" + tenantId,
                        embedding,
                        topK
                );

        try {

            QdrantSearchResponse response =
                    objectMapper.readValue(
                            rawResponse,
                            QdrantSearchResponse.class
                    );

            List<VectorSearchResult> results =
                    response.getResult()
                            .stream()
                            .map(point ->
                                    VectorSearchResult.builder()
                                            .chunkId(point.getId())
                                            .score(point.getScore())
                                            .text(
                                                    String.valueOf(
                                                            point.getPayload()
                                                                    .get("text")
                                                    )
                                            )
                                            .build()
                            )
                            .toList();

            return VectorSearchResponse.builder()
                    .results(results)
                    .totalHits(results.size())
                    .build();

        } catch (Exception ex) {

            throw new RuntimeException(
                    "Failed to parse Qdrant response",
                    ex
            );
        }
    }
}
