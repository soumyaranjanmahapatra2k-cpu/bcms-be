package com.bcms.modules.masterdata.dto;

public record CaseTypeResponse(
        Long id,
        String name,
        String code,
        String description,
        boolean active,
        String functionalTeamRole
) {}
