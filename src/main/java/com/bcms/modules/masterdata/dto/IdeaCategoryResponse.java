package com.bcms.modules.masterdata.dto;

public record IdeaCategoryResponse(
        Long id,
        String name,
        String code,
        String description,
        String sourceType,
        boolean active,
        String keywords,
        String functionalTeamRole
) {}
