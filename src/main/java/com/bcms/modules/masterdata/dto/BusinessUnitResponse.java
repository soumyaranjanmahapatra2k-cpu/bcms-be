package com.bcms.modules.masterdata.dto;

public record BusinessUnitResponse(
        Long id,
        String name,
        String code,
        String description,
        boolean active,
        String headUserId
) {}
