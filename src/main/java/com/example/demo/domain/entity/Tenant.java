package com.example.demo.domain.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "tenants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant {

    @Id
    private UUID id;

    private String name;

    @Column(name = "api_key")
    private String apiKey;

    @Enumerated(EnumType.STRING)
    private PlanType plan;

    @Column(name = "es_index_prefix")
    private String esIndexPrefix;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}