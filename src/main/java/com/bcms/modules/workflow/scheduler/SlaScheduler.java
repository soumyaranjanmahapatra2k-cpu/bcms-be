package com.bcms.modules.workflow.scheduler;

import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import com.bcms.modules.notification.service.NotificationService;
import com.bcms.modules.workflow.engine.WorkflowEngine;
import com.bcms.modules.workflow.entity.WorkflowStep;
import com.bcms.modules.workflow.repository.WorkflowStepRepository;
import com.bcms.modules.workflow.service.SlaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Scans active cases periodically. Sends an AT_RISK warning once when a case
 * enters its final 25% SLA window, and triggers automatic escalation when the
 * SLA is breached. Runs every 15 minutes by default; tunable via
 * {@code bcms.sla.scheduler.rate-ms} property.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SlaScheduler {

    private final BusinessCaseRepository caseRepo;
    private final WorkflowStepRepository stepRepo;
    private final WorkflowEngine engine;
    private final SlaService slaService;
    private final NotificationService notificationService;

    /** Run every 15 minutes (configurable). */
    @Scheduled(fixedRateString = "${bcms.sla.scheduler.rate-ms:900000}",
               initialDelayString = "${bcms.sla.scheduler.initial-delay-ms:60000}")
    @Transactional
    public void checkSlaBreach() {
        List<BusinessCase> active = caseRepo.findActiveWithSla();
        if (active.isEmpty()) return;
        log.debug("SLA scheduler scanning {} active cases", active.size());

        int warned = 0, breached = 0;
        for (BusinessCase c : active) {
            String state = slaService.evaluateState(c);
            try {
                if ("BREACHED".equals(state)) {
                    handleBreach(c);
                    breached++;
                } else if ("AT_RISK".equals(state) && shouldWarn(c)) {
                    handleWarning(c);
                    warned++;
                }
            } catch (Exception ex) {
                log.warn("SLA scheduler failed for case {}: {}", c.getCaseReferenceNo(), ex.getMessage());
            }
        }
        if (warned + breached > 0) {
            log.info("SLA scheduler: warned={}, auto-escalated={}", warned, breached);
        }
    }

    /** Avoid spamming AT_RISK warnings — only send once per breach window. */
    private boolean shouldWarn(BusinessCase c) {
        if (c.getSlaWarningSentOn() == null) return true;
        // resend every 4 hours if still at-risk
        return Duration.between(c.getSlaWarningSentOn(), LocalDateTime.now()).toHours() >= 4;
    }

    private void handleWarning(BusinessCase c) {
        long hoursLeft = c.getSlaDueOn() == null ? 0
                : Math.max(0, Duration.between(LocalDateTime.now(), c.getSlaDueOn()).toHours());
        if (c.getCurrentOwnerUserId() != null) {
            notificationService.send(c.getCurrentOwnerUserId(), "SLA_WARNING",
                    "SLA Warning: " + c.getCaseReferenceNo(),
                    "Case \"" + c.getTitle() + "\" is approaching SLA deadline (" + hoursLeft + "h remaining). Please act soon.",
                    c.getCaseId(), "/cases/" + c.getCaseId());
        }
        c.setSlaWarningSentOn(LocalDateTime.now());
    }

    private void handleBreach(BusinessCase c) {
        WorkflowStep step = c.getCurrentStepId() == null ? null
                : stepRepo.findById(c.getCurrentStepId()).orElse(null);
        if (step == null) {
            log.warn("Cannot auto-escalate case {} — no current step", c.getCaseReferenceNo());
            return;
        }
        engine.escalateInternal(c, step,
                "Auto-escalated by SLA scheduler — deadline missed by "
                        + Math.abs(Duration.between(c.getSlaDueOn(), LocalDateTime.now()).toHours()) + "h",
                "SLA_BREACH");
    }
}
