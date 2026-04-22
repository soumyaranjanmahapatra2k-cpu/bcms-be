package com.bcms.modules.workflow.service;

import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.workflow.engine.PriorityResolver;
import com.bcms.modules.workflow.entity.WorkflowStep;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Slf4j
@Service
public class SlaService {

    public static final int DEFAULT_SLA_HOURS = 48;

    public LocalDateTime computeDueDate(WorkflowStep step) {
        return computeDueDate(step, PriorityResolver.NORMAL);
    }

    public LocalDateTime computeDueDate(WorkflowStep step, String priority) {
        int baseHours = step.getSlaHours() == null ? DEFAULT_SLA_HOURS : step.getSlaHours();
        double mult = PriorityResolver.slaMultiplier(priority);
        long minutes = Math.max(15L, (long) Math.round(baseHours * 60.0 * mult));
        return LocalDateTime.now().plusMinutes(minutes);
    }

    public String evaluateState(BusinessCase c) {
        if (c.getSlaDueOn() == null) return "ON_TRACK";
        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(c.getSlaDueOn())) return "BREACHED";
        long minutesLeft = Duration.between(now, c.getSlaDueOn()).toMinutes();
        long totalMin = c.getSubmittedOn() == null ? 0
                : Duration.between(c.getSubmittedOn(), c.getSlaDueOn()).toMinutes();
        if (totalMin > 0 && minutesLeft * 4 < totalMin) return "AT_RISK";
        return "ON_TRACK";
    }
}