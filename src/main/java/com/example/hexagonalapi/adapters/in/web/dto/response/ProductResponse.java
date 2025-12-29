package com.example.hexagonalapi.adapters.in.web.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(
    UUID id,
    String nome,
    String sku,
    BigDecimal preco,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

