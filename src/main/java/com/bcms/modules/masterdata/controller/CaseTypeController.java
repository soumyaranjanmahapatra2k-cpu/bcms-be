package com.bcms.modules.masterdata.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.masterdata.dto.CaseTypeRequest;
import com.bcms.modules.masterdata.dto.CaseTypeResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.service.CaseTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master-data/case-types")
@RequiredArgsConstructor
public class CaseTypeController {

    private final CaseTypeService caseTypeService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CaseTypeResponse>>> getActiveCaseTypes() {
        return ResponseEntity.ok(ApiResponse.ok(caseTypeService.getActiveCaseTypes()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<CaseTypeResponse>>> getAllCaseTypes() {
        return ResponseEntity.ok(ApiResponse.ok(caseTypeService.getAllCaseTypes()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CaseTypeResponse>> getCaseTypeById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(caseTypeService.getCaseTypeById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CaseTypeResponse>> createCaseType(
            @Valid @RequestBody CaseTypeRequest request) {
        CaseTypeResponse created = caseTypeService.createCaseType(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Case Type created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CaseTypeResponse>> updateCaseType(
            @PathVariable Long id,
            @Valid @RequestBody MasterDataUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Case Type updated successfully",
                caseTypeService.updateCaseType(id, request)));
    }
}
