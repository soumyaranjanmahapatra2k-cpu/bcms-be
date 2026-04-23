package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.BusinessUnit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, Long> {

    List<BusinessUnit> findByIsActiveTrueOrderByBusinessUnitNameAsc();

    List<BusinessUnit> findAllByOrderByBusinessUnitNameAsc();

    Optional<BusinessUnit> findByBusinessUnitNameIgnoreCase(String name);

    Optional<BusinessUnit> findByBusinessUnitCodeIgnoreCase(String code);

    boolean existsByBusinessUnitNameIgnoreCase(String name);

    boolean existsByBusinessUnitCodeIgnoreCase(String code);
}
