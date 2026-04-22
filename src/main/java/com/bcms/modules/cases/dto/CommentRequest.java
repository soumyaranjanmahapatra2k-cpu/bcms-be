package com.bcms.modules.cases.dto;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(@NotBlank String text, String type) {}
