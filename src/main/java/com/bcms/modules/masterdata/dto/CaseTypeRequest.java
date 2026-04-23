package com.bcms.modules.masterdata.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CaseTypeRequest(
        @NotBlank(message = "Case type name is required")
        @Size(max = 120, message = "Case type name must not exceed 120 characters")
        String name,

        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description
) {}
