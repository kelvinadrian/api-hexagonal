package com.example.hexagonalapi.domain.exception;

import java.util.UUID;

public class ResourceNotFoundException extends DomainException {
    public ResourceNotFoundException(String resourceName, UUID id) {
        super(String.format("%s com id %s não encontrado", resourceName, id));
    }
}

