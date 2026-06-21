package com.example.demo.service.search;

import com.example.demo.domain.entity.DocumentChunk;
import com.example.demo.dto.request.SearchRequest;
import com.example.demo.dto.response.SearchResponse;
import com.example.demo.dto.response.SearchResult;
import com.example.demo.repository.DocumentChunkRepository;
import com.example.demo.search.cache.SearchCacheService;
import com.example.demo.security.TenantContextHolder;
import com.example.demo.service.indexing.ElasticsearchIndexService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KeywordSearchService {

    private static final Logger log =
            LoggerFactory.getLogger(KeywordSearchService.class);

    private final DocumentChunkRepository documentChunkRepository;
    private final ElasticsearchIndexService elasticsearchIndexService;
    private final SearchCacheService searchCacheService;
    private final ObjectMapper objectMapper;
    public SearchResponse search(SearchRequest request) {

        long startedAt = System.currentTimeMillis();

        String tenantId =
                TenantContextHolder.getTenantId();

        int topK =
                request.getTopK() == null
                        ? 10
                        : request.getTopK();

        String cacheKey =
                buildCacheKey(
                        tenantId,
                        request.getQuery(),
                        topK);

        try {

            String cached =
                    searchCacheService.get(cacheKey);

            if (cached != null) {

                SearchResponse response =
                        objectMapper.readValue(
                                cached,
                                SearchResponse.class);

                response.setCacheHit(true);

                return response;
            }

        } catch (Exception ex) {

            log.warn("Redis cache read failed", ex);
        }

        List<String> terms =
                tokenize(request.getQuery());

        List<SearchResult> results =
                searchElasticsearch(
                        tenantId,
                        request.getQuery(),
                        topK);

        if (results.isEmpty()) {

            results =
                    searchDatabase(
                            tenantId,
                            terms,
                            topK);
        }

        SearchResponse response =
                SearchResponse.builder()
                        .results(results)
                        .totalHits(results.size())
                        .latencyMs(
                                System.currentTimeMillis()
                                        - startedAt)
                        .cacheHit(false)
                        .build();

        try {

            searchCacheService.save(
                    cacheKey,
                    objectMapper.writeValueAsString(response));

        } catch (Exception ex) {

            log.warn("Redis cache write failed", ex);
        }

        return response;
    }

    private List<SearchResult> searchElasticsearch(
            String tenantId,
            String query,
            int topK) {

        try {
            return elasticsearchIndexService.search(
                    tenantId,
                    query,
                    topK);
        } catch (Exception ex) {
            log.warn("Elasticsearch keyword search unavailable", ex);
            return List.of();
        }
    }

    private List<SearchResult> searchDatabase(
            String tenantId,
            List<String> terms,
            int topK) {

        return documentChunkRepository
                .findTenantChunks(UUID.fromString(tenantId))
                .stream()
                .map(chunk -> toSearchResult(chunk, terms))
                .filter(result -> result.getScore() > 0)
                .sorted(Comparator.comparing(
                        SearchResult::getScore).reversed())
                .limit(topK)
                .toList();
    }

    private SearchResult toSearchResult(
            DocumentChunk chunk,
            List<String> terms) {

        return SearchResult.builder()
                .chunkId(chunk.getId().toString())
                .documentId(chunk.getDocument().getId().toString())
                .originalFilename(
                        chunk.getDocument().getOriginalFilename())
                .chunkIndex(chunk.getChunkIndex())
                .pageNumber(chunk.getPageNumber())
                .chunkText(chunk.getText())
                .score(score(chunk.getText(), terms))
                .build();
    }

    private double score(String text, List<String> terms) {

        String lowerText = text.toLowerCase(Locale.ROOT);
        double score = 0.0;

        for (String term : terms) {
            int fromIndex = 0;

            while (fromIndex < lowerText.length()) {
                int matchIndex = lowerText.indexOf(term, fromIndex);

                if (matchIndex < 0) {
                    break;
                }

                score += 1.0;
                fromIndex = matchIndex + term.length();
            }
        }

        return score;
    }

    private List<String> tokenize(String query) {

        return Arrays.stream(query.toLowerCase(Locale.ROOT)
                        .split("\\s+"))
                .map(String::trim)
                .filter(term -> !term.isBlank())
                .toList();
    }
    private String buildCacheKey(
            String tenantId,
            String query,
            int topK) {

        return "srch:" +
                tenantId +
                ":" +
                query.toLowerCase(Locale.ROOT).trim() +
                ":" +
                topK;
    }
}
