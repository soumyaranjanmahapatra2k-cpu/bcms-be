package com.bcms.modules.cases.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CaseCreateRequest(
    @NotBlank String title,
    @NotBlank String summary,
    @NotNull Long caseTypeId,
    @NotNull Long departmentId,
    @NotNull Long businessUnitId,
    Long categoryId,
    @NotBlank String businessJustification,
    BigDecimal estimatedCost,
    @NotBlank String expectedBenefit,
    String riskAssessment
) {}
