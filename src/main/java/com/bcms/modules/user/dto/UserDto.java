package com.bcms.modules.user.dto;

import java.util.List;

public record UserDto(
    String userId,
    String employeeCode,
    String fullName,
    String email,
    Long departmentId,
    String departmentName,
    Long businessUnitId,
    String businessUnitName,
    String status,
    List<String> roles,
    String managerUserId,
    String managerName,
    boolean departmentHead,
    String jobTitle
) {}
