package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.Tenant;
import com.stagecraft.intelligence.domain.entity.User;
import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;
import com.stagecraft.intelligence.domain.enums.DomainEnums.TenantStatus;
import com.stagecraft.intelligence.repository.TenantRepository;
import com.stagecraft.intelligence.repository.UserRepository;
import com.stagecraft.intelligence.security.JwtService;
import com.stagecraft.intelligence.web.dto.AuthResponse;
import com.stagecraft.intelligence.web.dto.LoginRequest;
import com.stagecraft.intelligence.web.dto.MeResponse;
import com.stagecraft.intelligence.web.dto.RegisterRequest;
import com.stagecraft.intelligence.web.dto.TenantView;
import com.stagecraft.intelligence.web.dto.UserView;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DomainConflictException("An account with this email already exists");
        }
        String slug = normalizeSlug(request.slug() == null || request.slug().isBlank()
                ? request.tenantName() : request.slug());
        if (tenantRepository.existsBySlugIgnoreCase(slug)) {
            slug = slug + "-" + System.currentTimeMillis() % 10000;
        }
        Tenant tenant = new Tenant();
        tenant.setName(request.tenantName().trim());
        tenant.setSlug(slug);
        tenant.setStatus(TenantStatus.ACTIVE);
        tenant.setPlan("ENTERPRISE");
        tenant.setAccentColor("#7c5cff");
        tenant.setLogoText(initials(request.tenantName()));
        tenant = tenantRepository.save(tenant);

        TenantContext.setTenantId(tenant.getId().toString());
        User user = new User();
        user.setTenantId(tenant.getId().toString());
        user.setEmail(email);
        user.setFullName(request.fullName().trim());
        user.setRole(Role.PLATFORM_ADMIN);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setAvatarColor("#7c5cff");
        user = userRepository.save(user);

        auditService.record("REGISTER_TENANT", "Tenant", tenant.getId().toString(),
                "New workspace " + tenant.getName() + " created by " + email, "SUCCESS");
        return buildResponse(user, tenant);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!user.isEnabled() || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        Tenant tenant = tenantRepository.findById(java.util.UUID.fromString(user.getTenantId()))
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
        if (tenant.getStatus() == TenantStatus.SUSPENDED) {
            throw new DomainConflictException("This workspace is suspended");
        }
        user.setLastLoginAt(Instant.now());
        userRepository.save(user);
        TenantContext.setTenantId(user.getTenantId());
        auditService.record("LOGIN", "User", user.getId().toString(), "Login from " + email, "SUCCESS");
        return buildResponse(user, tenant);
    }

    @Transactional(readOnly = true)
    public MeResponse me(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new NotFoundException("User not found"));
        Tenant tenant = tenantRepository.findById(java.util.UUID.fromString(user.getTenantId()))
                .orElseThrow(() -> new NotFoundException("Workspace not found"));
        return new MeResponse(toUserView(user), toTenantView(tenant));
    }

    private AuthResponse buildResponse(User user, Tenant tenant) {
        return new AuthResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                toUserView(user),
                toTenantView(tenant)
        );
    }

    public static UserView toUserView(User user) {
        return new UserView(user.getId(), user.getEmail(), user.getFullName(), user.getRole(),
                user.getTenantId(), user.getAvatarColor(), user.isEnabled());
    }

    public static TenantView toTenantView(Tenant tenant) {
        return new TenantView(tenant.getId(), tenant.getName(), tenant.getSlug(), tenant.getPlan(),
                tenant.getAccentColor(), tenant.getRegion());
    }

    private String normalizeSlug(String value) {
        String slug = value.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return slug.isBlank() ? "studio" : slug;
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }
}
