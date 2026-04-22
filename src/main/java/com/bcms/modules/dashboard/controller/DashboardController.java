package com.bcms.modules.dashboard.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.dashboard.dto.DashboardSummary;
import com.bcms.modules.dashboard.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService service;

    @GetMapping("/summary")
    public ApiResponse<DashboardSummary> summary() { return ApiResponse.ok(service.summary()); }
}
