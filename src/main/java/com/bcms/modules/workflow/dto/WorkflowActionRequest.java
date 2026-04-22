package com.bcms.modules.workflow.dto;

import jakarta.validation.constraints.NotBlank;

public record WorkflowActionRequest(
    @NotBlank String action,   // FORWARD, CLARIFICATION, REWORK, APPROVE, REJECT, MORE_INFO, ESCALATE
    @NotBlank String comment
) {}
