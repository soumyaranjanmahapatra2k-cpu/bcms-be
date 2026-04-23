package com.bcms.modules.masterdata.service.impl;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.MasterCodeGenerator;
import com.bcms.modules.masterdata.dto.DepartmentRequest;
import com.bcms.modules.masterdata.dto.DepartmentResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.entity.Department;
import com.bcms.modules.masterdata.repository.DepartmentRepository;
import com.bcms.modules.masterdata.service.DepartmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private static final String ENTITY_NAME = "Department";
    private static final String CODE_PREFIX = "DEPT";

    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getActiveDepartments() {
        return departmentRepository.findByIsActiveTrueOrderByDepartmentNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAllByOrderByDepartmentNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        return toResponse(findByIdOrThrow(id));
    }

    @Override
    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String trimmedName = request.name().trim();

        if (departmentRepository.existsByDepartmentNameIgnoreCase(trimmedName)) {
            throw new BusinessRuleException("Department with name '" + trimmedName + "' already exists");
        }

        String code = MasterCodeGenerator.generateUnique(
                CODE_PREFIX, trimmedName,
                c -> departmentRepository.existsByDepartmentCodeIgnoreCase(c)
        );

        Department department = Department.builder()
                .departmentName(trimmedName)
                .departmentCode(code)
                .departmentDescription(request.description())
                .isActive(true)
                .build();

        Department saved = departmentRepository.save(department);
        log.info("Created department: id={}, name={}, code={}", saved.getDepartmentId(), saved.getDepartmentName(), saved.getDepartmentCode());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DepartmentResponse updateDepartment(Long id, MasterDataUpdateRequest request) {
        Department department = findByIdOrThrow(id);

        if (request.name() != null && !request.name().isBlank()) {
            String trimmedName = request.name().trim();
            departmentRepository.findByDepartmentNameIgnoreCase(trimmedName)
                    .filter(existing -> !existing.getDepartmentId().equals(id))
                    .ifPresent(existing -> {
                        throw new BusinessRuleException("Department with name '" + trimmedName + "' already exists");
                    });
            department.setDepartmentName(trimmedName);
        }

        if (request.description() != null) {
            department.setDepartmentDescription(request.description().trim());
        }

        if (request.active() != null) {
            department.setIsActive(request.active());
        }

        if (request.headUserId() != null) {
            department.setHeadUserId(request.headUserId().isBlank() ? null : request.headUserId().trim());
        }

        Department saved = departmentRepository.save(department);
        log.info("Updated department: id={}, name={}", saved.getDepartmentId(), saved.getDepartmentName());
        return toResponse(saved);
    }

    private Department findByIdOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ENTITY_NAME, id));
    }

    private DepartmentResponse toResponse(Department entity) {
        return new DepartmentResponse(
                entity.getDepartmentId(),
                entity.getDepartmentName(),
                entity.getDepartmentCode(),
                entity.getDepartmentDescription(),
                entity.getIsActive(),
                entity.getHeadUserId()
        );
    }
}
