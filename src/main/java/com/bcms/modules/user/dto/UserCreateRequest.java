package com.bcms.modules.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record UserCreateRequest(
    String employeeCode,
    @NotBlank String fullName,
    @NotBlank @Email String email,
    @NotBlank String password,
    @NotNull Long departmentId,
    @NotNull Long businessUnitId,
    @NotEmpty List<String> roles,
    String status,
    String managerUserId,
    Boolean departmentHead,
    String jobTitle
) {}
