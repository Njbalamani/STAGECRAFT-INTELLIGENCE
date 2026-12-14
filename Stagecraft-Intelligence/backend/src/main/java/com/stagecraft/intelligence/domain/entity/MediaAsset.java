package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.MediaCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "media_assets", indexes = @Index(name = "idx_media_tenant_category", columnList = "tenantId,category"))
@Getter
@Setter
@NoArgsConstructor
public class MediaAsset extends TenantAwareEntity {

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private String originalName;

    @Column(nullable = false)
    private String contentType;

    private Long size = 0L;

    @Column(nullable = false)
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private MediaCategory category = MediaCategory.OTHER;

    private String entityType;

    private UUID entityId;

    private String uploadedBy;

    private String checksum;

    private String scanStatus = "CLEAN";

    @Column(length = 4000)
    private String description;

    private String tags;
}
