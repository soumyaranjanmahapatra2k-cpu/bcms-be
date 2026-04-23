package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.CaseType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CaseTypeRepository extends JpaRepository<CaseType, Long> {

    List<CaseType> findByIsActiveTrueOrderByTypeNameAsc();

    List<CaseType> findAllByOrderByTypeNameAsc();

    Optional<CaseType> findByTypeNameIgnoreCase(String name);

    Optional<CaseType> findByTypeCodeIgnoreCase(String code);

    boolean existsByTypeNameIgnoreCase(String name);

    boolean existsByTypeCodeIgnoreCase(String code);
}
