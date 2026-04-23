package com.bcms.modules.masterdata.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.masterdata.dto.StatusMasterResponse;
import com.bcms.modules.masterdata.service.StatusMasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master-data/statuses")
@RequiredArgsConstructor
public class StatusMasterController {

    private final StatusMasterService statusMasterService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StatusMasterResponse>>> getActiveStatuses() {
        return ResponseEntity.ok(ApiResponse.ok(statusMasterService.getActiveStatuses()));
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<StatusMasterResponse>>> getAllStatuses() {
        return ResponseEntity.ok(ApiResponse.ok(statusMasterService.getAllStatuses()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StatusMasterResponse>> getStatusById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(statusMasterService.getStatusById(id)));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<StatusMasterResponse>> getStatusByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.ok(statusMasterService.getStatusByCode(code)));
    }
}
