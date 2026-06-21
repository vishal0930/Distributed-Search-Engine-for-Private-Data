package com.example.demo.controller;

import com.example.demo.security.TenantContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/api/v1/test")
    public String test() {

        return "Tenant ID = "
                + TenantContextHolder.getTenantId();
    }
}