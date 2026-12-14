package com.stagecraft.intelligence.web.dto;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresIn,
        UserView user,
        TenantView tenant
) {
}
