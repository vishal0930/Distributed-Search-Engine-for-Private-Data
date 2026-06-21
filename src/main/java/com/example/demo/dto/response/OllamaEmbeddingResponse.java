package com.example.demo.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class OllamaEmbeddingResponse {

    private List<Float> embedding;
}