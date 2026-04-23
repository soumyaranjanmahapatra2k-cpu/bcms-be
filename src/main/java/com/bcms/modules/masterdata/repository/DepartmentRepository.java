package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    List<Department> findByIsActiveTrueOrderByDepartmentNameAsc();

    List<Department> findAllByOrderByDepartmentNameAsc();

    Optional<Department> findByDepartmentNameIgnoreCase(String name);

    Optional<Department> findByDepartmentCodeIgnoreCase(String code);

    boolean existsByDepartmentNameIgnoreCase(String name);

    boolean existsByDepartmentCodeIgnoreCase(String code);
}
