package com.stagecraft.intelligence.web.dto;

import java.util.UUID;

public record TenantView(
        UUID id,
        String name,
        String slug,
        String plan,
        String accentColor,
        String region
) {
}
