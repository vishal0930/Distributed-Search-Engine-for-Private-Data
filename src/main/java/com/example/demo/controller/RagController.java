package com.example.demo.controller;

import com.example.demo.dto.response.RagResponse;
import com.example.demo.security.TenantContextHolder;
import com.example.demo.service.rag.RagAnswerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rag")
public class RagController {

    private final RagAnswerService ragAnswerService;

    @PostMapping("/ask")
    public RagResponse ask(
            @RequestParam String question) {

        String tenantId =
                TenantContextHolder.getTenantId();

        return ragAnswerService.ask(
                tenantId,
                question
        );
    }
}