package com.example.demo.dto.response;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class QdrantSearchResponse {

    private List<QdrantPoint> result;

    @Data
    public static class QdrantPoint {

        private String id;
        private Double score;
        private Map<String, Object> payload;
    }
}