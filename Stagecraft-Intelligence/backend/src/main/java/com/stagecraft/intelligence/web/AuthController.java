package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.AuthService;
import com.stagecraft.intelligence.web.dto.AuthResponse;
import com.stagecraft.intelligence.web.dto.LoginRequest;
import com.stagecraft.intelligence.web.dto.MeResponse;
import com.stagecraft.intelligence.web.dto.RegisterRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Authentication")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Authenticate and obtain a JWT")
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @Operation(summary = "Create a new workspace with an administrator account")
    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @Operation(summary = "Current user and workspace profile")
    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal JwtPrincipal principal) {
        return authService.me(principal.email());
    }
}
