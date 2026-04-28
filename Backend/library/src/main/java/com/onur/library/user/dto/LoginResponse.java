package com.onur.library.user.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        String username,
        String role
) {
}