package com.stagecraft.intelligence.domain.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.stagecraft.intelligence.common.BaseEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_users_tenant", columnList = "tenantId"),
        @Index(name = "idx_users_email", columnList = "email", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
public class User extends BaseEntity {

    @Column(nullable = false, length = 64)
    private String tenantId;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private Role role = Role.VIEWER;

    @Column(nullable = false)
    private boolean enabled = true;

    private Instant lastLoginAt;

    private String avatarColor = "#7c5cff";

    private String phone;
}
