package com.example.demo.service;

import com.example.demo.domain.entity.PlanType;
import com.example.demo.domain.entity.Tenant;
import com.example.demo.dto.request.AuthTokenRequest;
import com.example.demo.dto.request.CreateTenantRequest;
import com.example.demo.dto.response.AuthTokenResponse;
import com.example.demo.dto.response.TenantResponse;
import com.example.demo.repository.TenantRepository;
import com.example.demo.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final TenantRepository tenantRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public TenantResponse createTenant(CreateTenantRequest request) {

        String apiKey = UUID.randomUUID().toString();

        Tenant tenant = Tenant.builder()
                .id(UUID.randomUUID())
                .name(request.getName())
                .apiKey(apiKey)
                .plan(PlanType.valueOf(request.getPlan().toUpperCase()))
                .esIndexPrefix("tenant")
                .createdAt(LocalDateTime.now())
                .build();

        tenantRepository.save(tenant);

        return TenantResponse.builder()
                .tenantId(tenant.getId().toString())
                .apiKey(apiKey)
                .plan(tenant.getPlan().name())
                .build();
    }

    public AuthTokenResponse login(AuthTokenRequest request) {

        Tenant tenant = tenantRepository
                .findByApiKey(request.getApiKey())
                .orElseThrow(() ->
                        new RuntimeException("Invalid API Key"));

        String token =
                jwtTokenProvider.generateToken(tenant.getId());

        return AuthTokenResponse.builder()
                .accessToken(token)
                .expiresIn(3600000)
                .build();
    }
}