package com.bcms.modules.masterdata.service;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.modules.masterdata.dto.CategoryDto;
import com.bcms.modules.masterdata.dto.MasterItemDto;
import com.bcms.modules.masterdata.entity.*;
import com.bcms.modules.masterdata.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MasterDataService {

    private final DepartmentRepository departmentRepo;
    private final BusinessUnitRepository buRepo;
    private final CaseTypeRepository caseTypeRepo;
    private final IdeaCategoryRepository categoryRepo;
    private final StatusMasterRepository statusRepo;

    /* ──── Departments ──── */

    @Transactional(readOnly = true)
    public List<MasterItemDto> departments() {
        return departmentRepo.findByActiveFlagTrueOrderByDepartmentName().stream()
                .map(d -> MasterItemDto.of(d.getDepartmentId(), d.getDepartmentName(), d.isActiveFlag())).toList();
    }

    @Transactional(readOnly = true)
    public List<MasterItemDto> allDepartments() {
        return departmentRepo.findAllByOrderByDepartmentNameAsc().stream()
                .map(d -> MasterItemDto.of(d.getDepartmentId(), d.getDepartmentName(), d.isActiveFlag())).toList();
    }

    @Transactional
    public MasterItemDto createDepartment(String name) {
        if (name == null || name.isBlank()) throw new BusinessRuleException("Name is required");
        departmentRepo.findByDepartmentNameIgnoreCase(name.trim()).ifPresent(e -> {
            throw new BusinessRuleException("Department already exists: " + name);
        });
        Department d = departmentRepo.save(Department.builder().departmentName(name.trim()).activeFlag(true).build());
        return MasterItemDto.of(d.getDepartmentId(), d.getDepartmentName(), true);
    }

    @Transactional
    public MasterItemDto updateDepartment(String id, String name, Boolean active) {
        Department d = departmentRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department", id));
        if (name != null && !name.isBlank()) {
            departmentRepo.findByDepartmentNameIgnoreCase(name.trim())
                    .filter(e -> !e.getDepartmentId().equals(id))
                    .ifPresent(e -> { throw new BusinessRuleException("Department name already exists"); });
            d.setDepartmentName(name.trim());
        }
        if (active != null) d.setActiveFlag(active);
        return MasterItemDto.of(d.getDepartmentId(), d.getDepartmentName(), d.isActiveFlag());
    }

    /* ──── Business Units ──── */

    @Transactional(readOnly = true)
    public List<MasterItemDto> businessUnits() {
        return buRepo.findByActiveFlagTrueOrderByBusinessUnitName().stream()
                .map(b -> MasterItemDto.of(b.getBusinessUnitId(), b.getBusinessUnitName(), b.isActiveFlag())).toList();
    }

    @Transactional(readOnly = true)
    public List<MasterItemDto> allBusinessUnits() {
        return buRepo.findAllByOrderByBusinessUnitNameAsc().stream()
                .map(b -> MasterItemDto.of(b.getBusinessUnitId(), b.getBusinessUnitName(), b.isActiveFlag())).toList();
    }

    @Transactional
    public MasterItemDto createBusinessUnit(String name) {
        if (name == null || name.isBlank()) throw new BusinessRuleException("Name is required");
        buRepo.findByBusinessUnitNameIgnoreCase(name.trim()).ifPresent(e -> {
            throw new BusinessRuleException("Business Unit already exists: " + name);
        });
        BusinessUnit b = buRepo.save(BusinessUnit.builder().businessUnitName(name.trim()).activeFlag(true).build());
        return MasterItemDto.of(b.getBusinessUnitId(), b.getBusinessUnitName(), true);
    }

    @Transactional
    public MasterItemDto updateBusinessUnit(String id, String name, Boolean active) {
        BusinessUnit b = buRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Business Unit", id));
        if (name != null && !name.isBlank()) {
            buRepo.findByBusinessUnitNameIgnoreCase(name.trim())
                    .filter(e -> !e.getBusinessUnitId().equals(id))
                    .ifPresent(e -> { throw new BusinessRuleException("Business Unit name already exists"); });
            b.setBusinessUnitName(name.trim());
        }
        if (active != null) b.setActiveFlag(active);
        return MasterItemDto.of(b.getBusinessUnitId(), b.getBusinessUnitName(), b.isActiveFlag());
    }

    /* ──── Case Types ──── */

    @Transactional(readOnly = true)
    public List<MasterItemDto> caseTypes() {
        return caseTypeRepo.findByActiveFlagTrueOrderByTypeName().stream()
                .map(c -> MasterItemDto.of(c.getCaseTypeId(), c.getTypeName(), c.getDescription(), c.isActiveFlag())).toList();
    }

    @Transactional(readOnly = true)
    public List<MasterItemDto> allCaseTypes() {
        return caseTypeRepo.findAllByOrderByTypeNameAsc().stream()
                .map(c -> MasterItemDto.of(c.getCaseTypeId(), c.getTypeName(), c.getDescription(), c.isActiveFlag())).toList();
    }

    @Transactional
    public MasterItemDto createCaseType(String name, String description) {
        if (name == null || name.isBlank()) throw new BusinessRuleException("Name is required");
        caseTypeRepo.findByTypeNameIgnoreCase(name.trim()).ifPresent(e -> {
            throw new BusinessRuleException("Case Type already exists: " + name);
        });
        CaseType c = caseTypeRepo.save(CaseType.builder().typeName(name.trim()).description(description).activeFlag(true).build());
        return MasterItemDto.of(c.getCaseTypeId(), c.getTypeName(), c.getDescription(), true);
    }

    @Transactional
    public MasterItemDto updateCaseType(String id, String name, String description, Boolean active) {
        CaseType c = caseTypeRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case Type", id));
        if (name != null && !name.isBlank()) {
            caseTypeRepo.findByTypeNameIgnoreCase(name.trim())
                    .filter(e -> !e.getCaseTypeId().equals(id))
                    .ifPresent(e -> { throw new BusinessRuleException("Case Type name already exists"); });
            c.setTypeName(name.trim());
        }
        if (description != null) c.setDescription(description);
        if (active != null) c.setActiveFlag(active);
        return MasterItemDto.of(c.getCaseTypeId(), c.getTypeName(), c.getDescription(), c.isActiveFlag());
    }

    /* ──── Categories ──── */

    @Transactional(readOnly = true)
    public List<CategoryDto> categories() {
        return categoryRepo.findByActiveFlagTrueOrderByCategoryName().stream()
                .map(c -> new CategoryDto(c.getCategoryId(), c.getCategoryName(), c.getSourceType(),
                        c.isAdminOverrideFlag(), c.isActiveFlag(), c.getKeywords())).toList();
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> allCategories() {
        return categoryRepo.findAllByOrderByCategoryNameAsc().stream()
                .map(c -> new CategoryDto(c.getCategoryId(), c.getCategoryName(), c.getSourceType(),
                        c.isAdminOverrideFlag(), c.isActiveFlag(), c.getKeywords())).toList();
    }

    @Transactional
    public CategoryDto createCategory(String name, String keywords) {
        if (name == null || name.isBlank()) throw new BusinessRuleException("Name is required");
        categoryRepo.findByCategoryNameIgnoreCase(name.trim()).ifPresent(e -> {
            throw new BusinessRuleException("Category already exists: " + name);
        });
        IdeaCategory c = categoryRepo.save(IdeaCategory.builder()
                .categoryName(name.trim()).sourceType("Manual").adminOverrideFlag(true).activeFlag(true).keywords(keywords).build());
        return new CategoryDto(c.getCategoryId(), c.getCategoryName(), c.getSourceType(),
                c.isAdminOverrideFlag(), c.isActiveFlag(), c.getKeywords());
    }

    @Transactional
    public CategoryDto updateCategory(String id, String name, String keywords, Boolean active) {
        IdeaCategory c = categoryRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
        if (name != null && !name.isBlank()) {
            categoryRepo.findByCategoryNameIgnoreCase(name.trim())
                    .filter(e -> !e.getCategoryId().equals(id))
                    .ifPresent(e -> { throw new BusinessRuleException("Category name already exists"); });
            c.setCategoryName(name.trim());
        }
        if (keywords != null) c.setKeywords(keywords);
        if (active != null) c.setActiveFlag(active);
        return new CategoryDto(c.getCategoryId(), c.getCategoryName(), c.getSourceType(),
                c.isAdminOverrideFlag(), c.isActiveFlag(), c.getKeywords());
    }

    /* ──── Statuses ──── */

    @Transactional(readOnly = true)
    public List<MasterItemDto> statuses() {
        return statusRepo.findAllByOrderByDisplayOrderAsc().stream()
                .map(s -> new MasterItemDto(s.getStatusId(), s.getStatusName(), s.getStatusCode(), null, true)).toList();
    }
}
