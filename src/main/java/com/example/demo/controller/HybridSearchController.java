package com.example.demo.controller;

import com.example.demo.dto.response.HybridSearchResponse;
import com.example.demo.service.search.HybridSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/search")
public class HybridSearchController {

    private final HybridSearchService hybridSearchService;

    @PostMapping("/hybrid")
    public HybridSearchResponse search(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {

        return hybridSearchService.search(
                query,
                topK
        );
    }
}
