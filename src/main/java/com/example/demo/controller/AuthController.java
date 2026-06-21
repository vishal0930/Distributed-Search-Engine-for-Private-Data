package com.example.demo.controller;

import com.example.demo.dto.request.AuthTokenRequest;
import com.example.demo.dto.request.CreateTenantRequest;
import com.example.demo.dto.response.AuthTokenResponse;
import com.example.demo.dto.response.TenantResponse;
import com.example.demo.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/tenants")
    public TenantResponse createTenant(
            @RequestBody CreateTenantRequest request) {

        return authService.createTenant(request);
    }

    @PostMapping("/token")
    public AuthTokenResponse token(
            @RequestBody AuthTokenRequest request) {

        return authService.login(request);
    }
}