package soa.dto;

import java.time.LocalDateTime;

/** Uniform JSON error body returned by GlobalExceptionHandler and Security handlers. */
public record ErrorResponse(
    int status,
    String error,
    String message,
    String path,
    LocalDateTime timestamp
) {}
