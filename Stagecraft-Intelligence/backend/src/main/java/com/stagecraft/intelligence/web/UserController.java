package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.security.JwtPrincipal;
import com.stagecraft.intelligence.service.UserService;
import com.stagecraft.intelligence.web.dto.UserView;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Workspace Users")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public List<UserView> list() {
        return userService.listTenantUsers();
    }

    @PostMapping
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public UserView create(@RequestBody Map<String, String> request) {
        return userService.createUser(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PLATFORM_ADMIN')")
    public UserView update(@PathVariable UUID id,
                           @RequestBody Map<String, Object> request,
                           @AuthenticationPrincipal JwtPrincipal principal) {
        return userService.updateUser(id, request, principal);
    }
}
