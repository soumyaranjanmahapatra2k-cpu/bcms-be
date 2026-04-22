package com.bcms.modules.report.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','MANAGEMENT','AUDITOR')")
public class ReportController {

    private final BusinessCaseRepository caseRepo;

    @GetMapping("/aging")
    public ApiResponse<List<Map<String, Object>>> aging() {
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> rows = caseRepo.findAll().stream()
                .filter(c -> !"APPROVED".equals(c.getStatusCode()) && !"REJECTED".equals(c.getStatusCode()))
                .map(c -> {
                    long days = c.getSubmittedOn() == null ? 0
                            : java.time.Duration.between(c.getSubmittedOn(), now).toDays();
                    Map<String, Object> r = new LinkedHashMap<>();
                    r.put("caseId", c.getCaseId());
                    r.put("reference", c.getCaseReferenceNo());
                    r.put("title", c.getTitle());
                    r.put("status", c.getStatusCode());
                    r.put("ageDays", days);
                    r.put("slaDueOn", c.getSlaDueOn());
                    return r;
                }).toList();
        return ApiResponse.ok(rows);
    }

    @GetMapping("/by-status")
    public ApiResponse<Map<String, Long>> byStatus() {
        return ApiResponse.ok(caseRepo.findAll().stream()
                .collect(Collectors.groupingBy(BusinessCase::getStatusCode, LinkedHashMap::new, Collectors.counting())));
    }

    @GetMapping("/by-department")
    public ApiResponse<Map<String, Long>> byDept() {
        return ApiResponse.ok(caseRepo.findAll().stream()
                .collect(Collectors.groupingBy(BusinessCase::getDepartmentId, LinkedHashMap::new, Collectors.counting())));
    }

    @GetMapping("/cost-summary")
    public ApiResponse<Map<String, BigDecimal>> costSummary() {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (BusinessCase c : caseRepo.findAll()) {
            BigDecimal cost = c.getEstimatedCost() == null ? BigDecimal.ZERO : c.getEstimatedCost();
            totals.merge(c.getStatusCode(), cost, BigDecimal::add);
        }
        return ApiResponse.ok(totals);
    }
}
