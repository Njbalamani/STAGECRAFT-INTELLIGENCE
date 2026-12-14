package com.stagecraft.intelligence.domain.entity;

import com.stagecraft.intelligence.common.TenantAwareEntity;
import com.stagecraft.intelligence.domain.enums.DomainEnums.VendorCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vendors", indexes = @Index(name = "idx_vendors_tenant_category", columnList = "tenantId,category"))
@Getter
@Setter
@NoArgsConstructor
public class Vendor extends TenantAwareEntity {

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private VendorCategory category = VendorCategory.OTHER;

    private String contactName;

    private String email;

    private String phone;

    private String address;

    private Double rating = 4.0;

    @Column(nullable = false)
    private boolean active = true;

    @Column(length = 4000)
    private String notes;

    private String website;

    private String paymentTerms = "NET 30";
}
