package com.bcms.modules.notification.dto;

import java.time.LocalDateTime;

public record NotificationDto(
    String notificationId,
    String type,
    String title,
    String message,
    String caseId,
    boolean read,
    String linkUrl,
    LocalDateTime createdOn
) {}
