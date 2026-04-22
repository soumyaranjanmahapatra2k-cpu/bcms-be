package com.bcms.modules.audit.dto;

import java.time.LocalDateTime;

public record AuditLogDto(
    String auditId,
    String actorUserId,
    String actorName,
    String actionType,
    String entityType,
    String entityId,
    String details,
    String ipAddress,
    LocalDateTime actionOn
) {}
