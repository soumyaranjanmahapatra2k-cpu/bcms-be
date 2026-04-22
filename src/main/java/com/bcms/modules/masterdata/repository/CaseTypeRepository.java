package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.CaseType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaseTypeRepository extends JpaRepository<CaseType, String> {
    List<CaseType> findByActiveFlagTrueOrderByTypeName();
    List<CaseType> findAllByOrderByTypeNameAsc();
    Optional<CaseType> findByTypeNameIgnoreCase(String name);
}
