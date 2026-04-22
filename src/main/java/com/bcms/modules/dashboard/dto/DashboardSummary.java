package com.bcms.modules.dashboard.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummary(
    long totalCases,
    long draft,
    long underReview,
    long pendingApproval,
    long approved,
    long rejected,
    long reworkRequired,
    long clarificationRequired,
    long slaBreached,
    long pendingForMe,
    Map<String, Long> casesByStatus,
    Map<String, Long> casesByType,
    List<RecentCase> recent
) {
    public record RecentCase(String caseId, String reference, String title, String status, String slaState) {}
}
