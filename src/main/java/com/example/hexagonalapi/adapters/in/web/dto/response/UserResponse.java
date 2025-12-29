package com.example.hexagonalapi.adapters.in.web.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserResponse(
    UUID id,
    String nome,
    String email,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {}

