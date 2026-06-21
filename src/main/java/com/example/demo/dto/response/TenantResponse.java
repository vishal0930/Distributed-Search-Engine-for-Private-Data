package com.example.demo.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TenantResponse {

    private String tenantId;

    private String apiKey;

    private String plan;
}