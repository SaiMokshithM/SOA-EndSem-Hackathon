package soa.dto;

public record AuthResponse(
    String message,
    String token,
    String tokenType,
    Long userId,
    String username,
    String role
) {}
