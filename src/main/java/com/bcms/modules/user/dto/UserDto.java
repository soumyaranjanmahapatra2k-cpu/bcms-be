package com.bcms.modules.user.dto;

import java.util.List;

public record UserDto(
    String userId,
    String employeeCode,
    String fullName,
    String email,
    String departmentId,
    String departmentName,
    String businessUnitId,
    String businessUnitName,
    String status,
    List<String> roles
) {}
