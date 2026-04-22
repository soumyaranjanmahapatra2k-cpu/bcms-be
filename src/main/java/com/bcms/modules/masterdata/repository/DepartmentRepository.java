package com.bcms.modules.masterdata.repository;

import com.bcms.modules.masterdata.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, String> {
    List<Department> findByActiveFlagTrueOrderByDepartmentName();
    List<Department> findAllByOrderByDepartmentNameAsc();
    Optional<Department> findByDepartmentNameIgnoreCase(String name);
}
