package com.bcms.modules.cases.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CaseListItem(
    String caseId,
    String caseReferenceNo,
    String title,
    String status,
    String caseTypeName,
    String departmentName,
    String requestorName,
    BigDecimal estimatedCost,
    LocalDateTime submittedOn,
    LocalDateTime slaDueOn,
    String slaState,
    String priorityLevel,
    int escalationLevel
) {}
