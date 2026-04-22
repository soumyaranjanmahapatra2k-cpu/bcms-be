package com.bcms.modules.cases.dto;

import jakarta.validation.constraints.NotBlank;

public record DuplicateCheckRequest(@NotBlank String title, @NotBlank String summary) {}
