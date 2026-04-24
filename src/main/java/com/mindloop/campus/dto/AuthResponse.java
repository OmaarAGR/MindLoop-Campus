package com.mindloop.campus.dto;

public record AuthResponse(
        String token,
        String tokenType,
        UserResponse user
) {
}
