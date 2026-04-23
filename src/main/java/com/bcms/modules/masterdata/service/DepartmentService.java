package com.bcms.modules.masterdata.service;

import com.bcms.modules.masterdata.dto.DepartmentRequest;
import com.bcms.modules.masterdata.dto.DepartmentResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;

import java.util.List;

public interface DepartmentService {

    /**
     * Get all active departments (for dropdowns).
     */
    List<DepartmentResponse> getActiveDepartments();

    /**
     * Get all departments including inactive (admin view).
     */
    List<DepartmentResponse> getAllDepartments();

    /**
     * Get a single department by ID.
     */
    DepartmentResponse getDepartmentById(Long id);

    /**
     * Create a new department. Auto-generates the department code.
     */
    DepartmentResponse createDepartment(DepartmentRequest request);

    /**
     * Update an existing department (name, description, active status).
     */
    DepartmentResponse updateDepartment(Long id, MasterDataUpdateRequest request);
}
