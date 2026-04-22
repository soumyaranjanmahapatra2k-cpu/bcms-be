package com.bcms.modules.dashboard.service;

import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import com.bcms.modules.dashboard.dto.DashboardSummary;
import com.bcms.modules.workflow.repository.CaseAssignmentRepository;
import com.bcms.modules.workflow.service.SlaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final BusinessCaseRepository caseRepo;
    private final CaseAssignmentRepository assignmentRepo;
    private final SlaService slaService;

    @Transactional(readOnly = true)
    public DashboardSummary summary() {
        List<BusinessCase> all = caseRepo.findAll();
        Map<String, Long> byStatus = all.stream()
                .collect(Collectors.groupingBy(BusinessCase::getStatusCode, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> byType = all.stream()
                .collect(Collectors.groupingBy(BusinessCase::getCaseTypeId, LinkedHashMap::new, Collectors.counting()));
        long breached = all.stream().filter(c -> c.getSlaDueOn() != null && c.getSlaDueOn().isBefore(LocalDateTime.now())
                && !List.of("APPROVED", "REJECTED").contains(c.getStatusCode())).count();
        long pendingForMe = assignmentRepo.findPendingForUser(SecurityUtil.currentUserId()).size();

        List<DashboardSummary.RecentCase> recent = caseRepo.findAll(PageRequest.of(0, 8, Sort.by(Sort.Order.desc("createdOn"))))
                .stream().map(c -> new DashboardSummary.RecentCase(c.getCaseId(), c.getCaseReferenceNo(),
                        c.getTitle(), c.getStatusCode(), slaService.evaluateState(c))).toList();

        return new DashboardSummary(
                all.size(),
                byStatus.getOrDefault("DRAFT", 0L),
                byStatus.getOrDefault("UNDER_REVIEW", 0L),
                byStatus.getOrDefault("PENDING_APPROVAL", 0L),
                byStatus.getOrDefault("APPROVED", 0L),
                byStatus.getOrDefault("REJECTED", 0L),
                byStatus.getOrDefault("REWORK_REQUIRED", 0L),
                byStatus.getOrDefault("CLARIFICATION_REQUIRED", 0L),
                breached, pendingForMe, byStatus, byType, recent);
    }
}
