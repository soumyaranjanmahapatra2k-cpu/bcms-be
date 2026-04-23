package com.bcms.modules.masterdata.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.masterdata.dto.BusinessUnitRequest;
import com.bcms.modules.masterdata.dto.BusinessUnitResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.service.BusinessUnitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master-data/business-units")
@RequiredArgsConstructor
public class BusinessUnitController {

    private final BusinessUnitService businessUnitService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<BusinessUnitResponse>>> getActiveBusinessUnits() {
        return ResponseEntity.ok(ApiResponse.ok(businessUnitService.getActiveBusinessUnits()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<BusinessUnitResponse>>> getAllBusinessUnits() {
        return ResponseEntity.ok(ApiResponse.ok(businessUnitService.getAllBusinessUnits()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BusinessUnitResponse>> getBusinessUnitById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(businessUnitService.getBusinessUnitById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BusinessUnitResponse>> createBusinessUnit(
            @Valid @RequestBody BusinessUnitRequest request) {
        BusinessUnitResponse created = businessUnitService.createBusinessUnit(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Business Unit created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BusinessUnitResponse>> updateBusinessUnit(
            @PathVariable Long id,
            @Valid @RequestBody MasterDataUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Business Unit updated successfully",
                businessUnitService.updateBusinessUnit(id, request)));
    }
}
