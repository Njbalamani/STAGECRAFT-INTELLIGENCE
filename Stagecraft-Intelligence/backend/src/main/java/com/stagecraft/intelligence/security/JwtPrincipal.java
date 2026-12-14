package com.stagecraft.intelligence.security;

import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;

import java.util.UUID;

public record JwtPrincipal(
        UUID userId,
        String email,
        String fullName,
        String tenantId,
        Role role
) {
}
