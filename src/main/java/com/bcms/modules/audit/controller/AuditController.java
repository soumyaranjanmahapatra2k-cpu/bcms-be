package com.bcms.modules.audit.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.dto.PageResponse;
import com.bcms.modules.audit.dto.AuditLogDto;
import com.bcms.modules.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','AUDITOR','MANAGEMENT')")
public class AuditController {

    private final AuditService service;

    @GetMapping
    public ApiResponse<PageResponse<AuditLogDto>> list(
            @RequestParam(required = false) String actor,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return ApiResponse.ok(PageResponse.of(service.search(actor, entityType, entityId, action, PageRequest.of(page, size))));
    }
}
