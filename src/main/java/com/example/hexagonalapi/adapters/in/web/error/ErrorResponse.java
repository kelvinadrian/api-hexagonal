package com.example.hexagonalapi.adapters.in.web.error;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    String correlationId,
    List<FieldError> fieldErrors
) {
    public record FieldError(String field, String message) {}
    
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            error,
            message,
            path,
            null,
            null
        );
    }
    
    public static ErrorResponse withFields(int status, String error, String message, 
                                          String path, List<FieldError> fieldErrors) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            error,
            message,
            path,
            null,
            fieldErrors
        );
    }
}

