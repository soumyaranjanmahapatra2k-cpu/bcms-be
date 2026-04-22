package com.bcms.modules.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record UserUpdateRequest(
    String employeeCode,
    @NotBlank String fullName,
    @NotBlank String departmentId,
    @NotBlank String businessUnitId,
    String status,
    List<String> roles
) {}
