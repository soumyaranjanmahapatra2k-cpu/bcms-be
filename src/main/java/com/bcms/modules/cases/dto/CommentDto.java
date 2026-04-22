package com.bcms.modules.cases.dto;

import java.time.LocalDateTime;

public record CommentDto(
    String commentId,
    String caseId,
    String authorId,
    String authorName,
    String text,
    String type,
    LocalDateTime createdOn
) {}
