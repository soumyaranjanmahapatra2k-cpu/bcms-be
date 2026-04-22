package com.bcms.modules.cases.dto;

import java.math.BigDecimal;

public record CaseUpdateRequest(
    String title,
    String summary,
    String caseTypeId,
    String departmentId,
    String businessUnitId,
    String categoryId,
    String businessJustification,
    BigDecimal estimatedCost,
    String expectedBenefit,
    String riskAssessment
) {}
