package com.bcms.modules.workflow.dto;

import jakarta.validation.constraints.NotBlank;

public record ReassignRequest(@NotBlank String toUserId, String reason) {}
