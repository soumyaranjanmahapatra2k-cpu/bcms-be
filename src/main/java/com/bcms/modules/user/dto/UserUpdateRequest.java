package com.bcms.modules.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UserUpdateRequest(
    String employeeCode,
    @NotBlank String fullName,
    @NotNull Long departmentId,
    @NotNull Long businessUnitId,
    String status,
    List<String> roles,
    String managerUserId,
    Boolean departmentHead,
    String jobTitle
) {}
