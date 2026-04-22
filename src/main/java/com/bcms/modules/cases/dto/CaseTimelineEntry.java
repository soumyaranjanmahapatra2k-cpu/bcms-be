package com.bcms.modules.cases.dto;

import java.time.LocalDateTime;

public record CaseTimelineEntry(
    String entryId,
    String actionType,
    String actorName,
    String comment,
    String fromStatus,
    String toStatus,
    LocalDateTime actionOn
) {}
