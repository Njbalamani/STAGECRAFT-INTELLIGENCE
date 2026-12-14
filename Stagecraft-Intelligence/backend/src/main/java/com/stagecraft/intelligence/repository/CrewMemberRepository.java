package com.stagecraft.intelligence.repository;

import com.stagecraft.intelligence.domain.entity.CrewMember;
import com.stagecraft.intelligence.domain.enums.DomainEnums.CrewRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CrewMemberRepository extends JpaRepository<CrewMember, UUID> {
    List<CrewMember> findAllByOrderByFullNameAsc();

    List<CrewMember> findByRoleOrderByFullNameAsc(CrewRole role);

    List<CrewMember> findByFullNameContainingIgnoreCaseOrderByFullNameAsc(String name);

    long countByActiveTrue();
}
