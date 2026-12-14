package com.stagecraft.intelligence.web.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String tenantName,
        String slug,
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @Size(min = 8, max = 128) String password
) {
}
