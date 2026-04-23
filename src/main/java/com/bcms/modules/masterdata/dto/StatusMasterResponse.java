package com.bcms.modules.masterdata.dto;

public record StatusMasterResponse(
        Long id,
        String statusCode,
        String displayName,
        String description,
        boolean isTerminal,
        Integer displayOrder,
        boolean active
) {}
