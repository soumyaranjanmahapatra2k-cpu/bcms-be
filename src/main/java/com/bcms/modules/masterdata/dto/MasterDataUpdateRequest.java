package com.bcms.modules.masterdata.dto;

import jakarta.validation.constraints.Size;

/**
 * Generic update request for master data entities.
 * All fields are optional — only non-null fields will be applied.
 */
public record MasterDataUpdateRequest(
        @Size(max = 120, message = "Name must not exceed 120 characters")
        String name,

        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        Boolean active,

        String keywords,

        String sourceType,

        /** For department / business unit: user-id of the head. */
        String headUserId,

        /** For idea_category / case_type: role name of the functional team. */
        String functionalTeamRole
) {}
