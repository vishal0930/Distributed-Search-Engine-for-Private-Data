package com.example.demo.controller;

import com.example.demo.service.rag.EmbeddingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class EmbeddingController {

    private final EmbeddingService embeddingService;

    @GetMapping("/embedding-test")
    public List<Float> embedding(
            @RequestParam String text) {

        return embeddingService.generateEmbedding(text);
    }
}
