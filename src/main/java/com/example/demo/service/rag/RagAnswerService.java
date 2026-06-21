package com.example.demo.service.rag;

import com.example.demo.dto.request.OllamaGenerateRequest;
import com.example.demo.dto.response.OllamaGenerateResponse;
import com.example.demo.dto.response.RagResponse;
import com.example.demo.dto.response.SourceCitation;
import com.example.demo.dto.response.VectorSearchResult;
import com.example.demo.service.search.HybridSearchService;
import com.example.demo.service.search.VectorSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagAnswerService {

    private final HybridSearchService hybridSearchService;
    private final RestTemplate restTemplate;

    private static final String OLLAMA_URL =
            "http://localhost:11434/api/generate";

    public RagResponse ask(
            String tenantId,
            String question) {


        var searchResponse =
                hybridSearchService.search(
                        question,
                        5
                );
        if (searchResponse.getVectorResults()
                .getResults()
                .isEmpty()) {

            return RagResponse.builder()
                    .answer("I could not find that information in the uploaded documents.")
                    .sources(List.of())
                    .build();
        }
        double bestScore =
                searchResponse.getVectorResults()
                        .getResults()
                        .get(0)
                        .getScore();;

        if (bestScore < 0.6) {

            return RagResponse.builder()
                    .answer("I could not find that information in the uploaded documents.")
                    .sources(List.of())
                    .build();
        }
        List<SourceCitation> sources =
                searchResponse.getVectorResults()
                        .getResults()
                        .stream()
                        .map(result ->
                                SourceCitation.builder()
                                        .documentName("resume.pdf")
                                        .chunkId(result.getChunkId())
                                        .score(result.getScore())
                                        .build()
                        )
                        .toList();
        String context =
                searchResponse.getVectorResults()
                        .getResults()
                        .stream()
                        .map(VectorSearchResult::getText)
                        .collect(Collectors.joining("\n\n"));

        String prompt =
                """
                        You are a document question-answering assistant.
                        
                        Answer ONLY using the provided context.
                        
                        Do not add information that is not present
                        in the context.
                        
                        Do not make assumptions.
                        
                        If information is missing, say:
                        "I could not find that information in the uploaded documents."

                Context:
                %s

                Question:
                %s

                Answer:
                """.formatted(
                        context,
                        question
                );

        OllamaGenerateRequest request =
                new OllamaGenerateRequest(
                        "llama3.2:3b",
                        prompt,
                        false
                );

        OllamaGenerateResponse response =
                restTemplate.postForObject(
                        OLLAMA_URL,
                        request,
                        OllamaGenerateResponse.class
                );

        return RagResponse.builder()
                .answer(response.getResponse())
                .sources(sources)
                .build();
    }
}