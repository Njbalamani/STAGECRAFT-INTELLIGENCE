package com.stagecraft.intelligence.web.dto;

import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;

import java.util.UUID;

public record UserView(
        UUID id,
        String email,
        String fullName,
        Role role,
        String tenantId,
        String avatarColor,
        boolean enabled
) {
}
