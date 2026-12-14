package com.stagecraft.intelligence.service;

import com.stagecraft.intelligence.common.Audited;
import com.stagecraft.intelligence.common.NotFoundException;
import com.stagecraft.intelligence.domain.entity.Vendor;
import com.stagecraft.intelligence.domain.enums.DomainEnums.VendorCategory;
import com.stagecraft.intelligence.repository.VendorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VendorService {

    private final VendorRepository vendorRepository;

    @Transactional(readOnly = true)
    public List<Vendor> list(VendorCategory category) {
        return category == null
                ? vendorRepository.findAllByOrderByNameAsc()
                : vendorRepository.findByCategoryOrderByNameAsc(category);
    }

    @Transactional
    @Audited(action = "CREATE_VENDOR", entityType = "Vendor")
    public Vendor create(Vendor vendor) {
        vendor.setId(null);
        return vendorRepository.save(vendor);
    }

    @Transactional
    @Audited(action = "UPDATE_VENDOR", entityType = "Vendor")
    public Vendor update(UUID id, Vendor payload) {
        Vendor vendor = get(id);
        vendor.setName(payload.getName());
        vendor.setCategory(payload.getCategory());
        vendor.setContactName(payload.getContactName());
        vendor.setEmail(payload.getEmail());
        vendor.setPhone(payload.getPhone());
        vendor.setAddress(payload.getAddress());
        vendor.setRating(payload.getRating());
        vendor.setActive(payload.isActive());
        vendor.setNotes(payload.getNotes());
        vendor.setWebsite(payload.getWebsite());
        vendor.setPaymentTerms(payload.getPaymentTerms());
        return vendorRepository.save(vendor);
    }

    @Transactional(readOnly = true)
    public Vendor get(UUID id) {
        return vendorRepository.findById(id).orElseThrow(() -> NotFoundException.of("Vendor", id));
    }

    @Transactional
    @Audited(action = "DELETE_VENDOR", entityType = "Vendor")
    public void delete(UUID id) {
        vendorRepository.delete(get(id));
    }
}
