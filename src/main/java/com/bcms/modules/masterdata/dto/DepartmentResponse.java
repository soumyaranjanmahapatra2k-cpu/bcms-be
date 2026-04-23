package com.bcms.modules.masterdata.dto;

public record DepartmentResponse(
        Long id,
        String name,
        String code,
        String description,
        boolean active,
        String headUserId
) {}
