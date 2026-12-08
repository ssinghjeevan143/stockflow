package com.stockflow.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        Long userId,
        String email,
        Long organizationId,
        String organizationName
) {
}
