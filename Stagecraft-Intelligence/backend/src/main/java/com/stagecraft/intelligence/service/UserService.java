package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.DomainConflictException;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.common.TenantContext;
import com.stagecraft.intelligence.domain.entity.User;
import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;
import com.stagecraft.intelligence.repository.UserRepository;
import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.web.dto.UserView;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UserView> listTenantUsers() {
        String tenantId = TenantContext.requireTenantId();
        return userRepository.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .map(AuthService::toUserView)
                .toList();
    }

    @Transactional
    @Audited(action = "CREATE_USER", entityType = "User")
    public UserView createUser(Map<String, String> request) {
        String email = required(request, "email").toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DomainConflictException("An account with this email already exists");
        }
        User user = new User();
        user.setTenantId(TenantContext.requireTenantId());
        user.setEmail(email);
        user.setFullName(required(request, "fullName"));
        user.setRole(parseRole(request.getOrDefault("role", "VIEWER")));
        String password = request.getOrDefault("password", "Stagecraft#2026");
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setAvatarColor(request.getOrDefault("avatarColor", "#22d3ee"));
        user.setPhone(request.get("phone"));
        user = userRepository.save(user);
        return AuthService.toUserView(user);
    }

    @Transactional
    @Audited(action = "UPDATE_USER", entityType = "User")
    public UserView updateUser(UUID id, Map<String, Object> request, JwtPrincipal actor) {
        User user = userRepository.findById(id).orElseThrow(() -> NotFoundException.of("User", id));
        if (!user.getTenantId().equals(TenantContext.requireTenantId())) {
            throw new AccessDeniedException("Cross-tenant user update rejected");
        }
        if (request.containsKey("fullName")) {
            user.setFullName(String.valueOf(request.get("fullName")));
        }
        if (request.containsKey("role")) {
            user.setRole(parseRole(String.valueOf(request.get("role"))));
        }
        if (request.containsKey("enabled")) {
            boolean enabled = Boolean.parseBoolean(String.valueOf(request.get("enabled")));
            if (!enabled && user.getEmail().equalsIgnoreCase(actor.email())) {
                throw new DomainConflictException("You cannot disable your own account");
            }
            user.setEnabled(enabled);
        }
        if (request.containsKey("avatarColor")) {
            user.setAvatarColor(String.valueOf(request.get("avatarColor")));
        }
        if (request.get("password") != null && !String.valueOf(request.get("password")).isBlank()) {
            String password = String.valueOf(request.get("password"));
            if (password.length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters");
            }
            user.setPasswordHash(passwordEncoder.encode(password));
        }
        return AuthService.toUserView(userRepository.save(user));
    }

    private Role parseRole(String value) {
        try {
            return Role.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Unknown role: " + value);
        }
    }

    private String required(Map<String, String> request, String key) {
        String value = request.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(key + " is required");
        }
        return value;
    }
}
