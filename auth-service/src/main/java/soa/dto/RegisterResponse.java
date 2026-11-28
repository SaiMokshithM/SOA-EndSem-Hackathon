package soa.dto;

public record RegisterResponse(
    String message,
    Long userId,
    String username,
    String email,
    String role
) {}
