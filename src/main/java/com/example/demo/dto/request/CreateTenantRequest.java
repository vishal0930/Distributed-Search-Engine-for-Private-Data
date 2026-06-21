package com.example.demo.dto.request;

import lombok.Data;

@Data
public class CreateTenantRequest {

    private String name;
    private String plan;
}