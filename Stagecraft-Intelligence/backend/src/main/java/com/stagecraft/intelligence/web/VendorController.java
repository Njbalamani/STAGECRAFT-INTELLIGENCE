package com.stagecraft.intelligence.web;

import com.stagecraft.intelligence.domain.entity.Vendor;
import com.stagecraft.intelligence.domain.enums.DomainEnums.VendorCategory;
import com.stagecraft.intelligence.service.VendorService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@Tag(name = "Vendors")
@RestController
@RequestMapping("/api/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @GetMapping
    public List<Vendor> list(@RequestParam(required = false) VendorCategory category) {
        return vendorService.list(category);
    }

    @GetMapping("/{id}")
    public Vendor get(@PathVariable UUID id) {
        return vendorService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public Vendor create(@RequestBody Vendor vendor) {
        return vendorService.create(vendor);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER','FINANCE')")
    public Vendor update(@PathVariable UUID id, @RequestBody Vendor vendor) {
        return vendorService.update(id, vendor);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PLATFORM_ADMIN','PRODUCER')")
    public void delete(@PathVariable UUID id) {
        vendorService.delete(id);
    }
}
