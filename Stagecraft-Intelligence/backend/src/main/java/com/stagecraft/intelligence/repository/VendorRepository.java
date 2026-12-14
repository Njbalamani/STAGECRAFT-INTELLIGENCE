package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.Vendor;
import com.stagecraft.intelligence.domain.enums.DomainEnums.VendorCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VendorRepository extends JpaRepository<Vendor, UUID> {
    List<Vendor> findAllByOrderByNameAsc();

    List<Vendor> findByCategoryOrderByNameAsc(VendorCategory category);
}
