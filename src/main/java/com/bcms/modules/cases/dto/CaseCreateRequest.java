package com.bcms.modules.cases.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record CaseCreateRequest(
    @NotBlank String title,
    @NotBlank String summary,
    @NotBlank String caseTypeId,
    @NotBlank String departmentId,
    @NotBlank String businessUnitId,
    String categoryId,
    @NotBlank String businessJustification,
    BigDecimal estimatedCost,
    @NotBlank String expectedBenefit,
    String riskAssessment
) {}
