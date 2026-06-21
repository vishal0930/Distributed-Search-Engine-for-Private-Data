package com.example.demo.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SearchRequest {

    @NotBlank
    private String query;

    @Min(1)
    @Max(50)
    private Integer topK = 10;
}
