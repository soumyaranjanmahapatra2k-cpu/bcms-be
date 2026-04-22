package com.bcms.modules.masterdata.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.masterdata.dto.CategoryDto;
import com.bcms.modules.masterdata.dto.MasterItemDto;
import com.bcms.modules.masterdata.service.MasterDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/master-data")
@RequiredArgsConstructor
public class MasterDataController {

    private final MasterDataService service;

    /* ──── Read (active only for dropdowns) ──── */
    @GetMapping("/departments")     public ApiResponse<List<MasterItemDto>> dept() { return ApiResponse.ok(service.departments()); }
    @GetMapping("/business-units")  public ApiResponse<List<MasterItemDto>> bu()   { return ApiResponse.ok(service.businessUnits()); }
    @GetMapping("/case-types")      public ApiResponse<List<MasterItemDto>> ct()   { return ApiResponse.ok(service.caseTypes()); }
    @GetMapping("/categories")      public ApiResponse<List<CategoryDto>> cat()    { return ApiResponse.ok(service.categories()); }
    @GetMapping("/statuses")        public ApiResponse<List<MasterItemDto>> stat() { return ApiResponse.ok(service.statuses()); }

    /* ──── Read all (admin — includes inactive) ──── */
    @GetMapping("/departments/all")     @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<MasterItemDto>> allDept() { return ApiResponse.ok(service.allDepartments()); }
    @GetMapping("/business-units/all")  @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<MasterItemDto>> allBu()   { return ApiResponse.ok(service.allBusinessUnits()); }
    @GetMapping("/case-types/all")      @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<MasterItemDto>> allCt()   { return ApiResponse.ok(service.allCaseTypes()); }
    @GetMapping("/categories/all")      @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<CategoryDto>> allCat()    { return ApiResponse.ok(service.allCategories()); }

    /* ──── Create ──── */
    @PostMapping("/departments") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> addDept(@RequestBody Map<String, String> body) {
        return ApiResponse.ok("Department created successfully", service.createDepartment(body.get("name")));
    }

    @PostMapping("/business-units") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> addBu(@RequestBody Map<String, String> body) {
        return ApiResponse.ok("Business Unit created successfully", service.createBusinessUnit(body.get("name")));
    }

    @PostMapping("/case-types") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> addCaseType(@RequestBody Map<String, String> body) {
        return ApiResponse.ok("Case Type created successfully", service.createCaseType(body.get("name"), body.get("description")));
    }

    @PostMapping("/categories") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CategoryDto> addCategory(@RequestBody Map<String, String> body) {
        return ApiResponse.ok("Category created successfully", service.createCategory(body.get("name"), body.get("keywords")));
    }

    /* ──── Update ──── */
    @PutMapping("/departments/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> updateDept(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Boolean active = body.get("active") instanceof Boolean b ? b : null;
        return ApiResponse.ok("Department updated", service.updateDepartment(id, (String) body.get("name"), active));
    }

    @PutMapping("/business-units/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> updateBu(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Boolean active = body.get("active") instanceof Boolean b ? b : null;
        return ApiResponse.ok("Business Unit updated", service.updateBusinessUnit(id, (String) body.get("name"), active));
    }

    @PutMapping("/case-types/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<MasterItemDto> updateCaseType(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Boolean active = body.get("active") instanceof Boolean b ? b : null;
        return ApiResponse.ok("Case Type updated", service.updateCaseType(id, (String) body.get("name"), (String) body.get("description"), active));
    }

    @PutMapping("/categories/{id}") @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<CategoryDto> updateCategory(@PathVariable String id, @RequestBody Map<String, Object> body) {
        Boolean active = body.get("active") instanceof Boolean b ? b : null;
        return ApiResponse.ok("Category updated", service.updateCategory(id,
                (String) body.get("name"), (String) body.get("keywords"), active));
    }
}
