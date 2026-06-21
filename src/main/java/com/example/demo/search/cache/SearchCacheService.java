package com.example.demo.search.cache;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class SearchCacheService {

    private final StringRedisTemplate redisTemplate;

    public void save(String key, String value) {
        redisTemplate.opsForValue()
                .set(key, value, Duration.ofMinutes(5));
    }

    public String get(String key) {
        return redisTemplate.opsForValue().get(key);
    }
}