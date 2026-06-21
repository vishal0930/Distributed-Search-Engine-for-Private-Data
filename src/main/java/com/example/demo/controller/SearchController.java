package com.example.demo.controller;

import com.example.demo.dto.request.SearchRequest;
import com.example.demo.dto.response.SearchResponse;
import com.example.demo.service.search.KeywordSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final KeywordSearchService keywordSearchService;

    @PostMapping("/keyword")
    public SearchResponse keyword(
            @Valid @RequestBody SearchRequest request) {

        return keywordSearchService.search(request);
    }
}
