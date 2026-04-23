package com.bcms.modules.cases.dto;

import java.math.BigDecimal;

public record CaseUpdateRequest(
    String title,
    String summary,
    Long caseTypeId,
    Long departmentId,
    Long businessUnitId,
    Long categoryId,
    String businessJustification,
    BigDecimal estimatedCost,
    String expectedBenefit,
    String riskAssessment
) {}
