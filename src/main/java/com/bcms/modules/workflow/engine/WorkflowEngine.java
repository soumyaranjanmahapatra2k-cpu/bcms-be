package com.bcms.modules.workflow.engine;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.DuplicateActionException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.audit.service.AuditService;
import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import com.bcms.modules.masterdata.repository.BusinessUnitRepository;
import com.bcms.modules.masterdata.repository.CaseTypeRepository;
import com.bcms.modules.masterdata.repository.DepartmentRepository;
import com.bcms.modules.masterdata.repository.IdeaCategoryRepository;
import com.bcms.modules.notification.service.NotificationService;
import com.bcms.modules.user.entity.UserDelegation;
import com.bcms.modules.user.repository.UserDelegationRepository;
import com.bcms.modules.user.repository.UserRepository;
import com.bcms.modules.user.repository.UserRoleRepository;
import com.bcms.modules.workflow.entity.CaseAssignment;
import com.bcms.modules.workflow.entity.CaseHistory;
import com.bcms.modules.workflow.entity.WorkflowDefinition;
import com.bcms.modules.workflow.entity.WorkflowStep;
import com.bcms.modules.workflow.repository.CaseAssignmentRepository;
import com.bcms.modules.workflow.repository.CaseHistoryRepository;
import com.bcms.modules.workflow.repository.EscalationRuleRepository;
import com.bcms.modules.workflow.repository.WorkflowStepRepository;
import com.bcms.modules.workflow.service.RoutingService;
import com.bcms.modules.workflow.service.SlaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowEngine {

    private final BusinessCaseRepository caseRepo;
    private final WorkflowStepRepository stepRepo;
    private final CaseAssignmentRepository assignmentRepo;
    private final CaseHistoryRepository historyRepo;
    private final EscalationRuleRepository escalationRuleRepo;
    private final UserRoleRepository userRoleRepo;
    private final UserRepository userRepo;
    private final UserDelegationRepository delegationRepo;
    private final RoutingService routingService;
    private final SlaService slaService;
    private final NotificationService notificationService;
    private final AuditService auditService;
    private final AssigneeResolutionService assigneeResolver;
    private final DepartmentRepository departmentRepo;
    private final BusinessUnitRepository businessUnitRepo;
    private final IdeaCategoryRepository categoryRepo;
    private final CaseTypeRepository caseTypeRepo;

    /** Submit a draft (or returned) case: resolves workflow, sets first step, creates assignments. */
    @Transactional
    public BusinessCase submit(BusinessCase c) {
        if (!"DRAFT".equals(c.getStatusCode()) && !"REWORK_REQUIRED".equals(c.getStatusCode())
                && !"CLARIFICATION_REQUIRED".equals(c.getStatusCode())
                && !"MORE_INFO_REQUIRED".equals(c.getStatusCode())) {
            throw new BusinessRuleException("Case cannot be submitted from status: " + c.getStatusCode());
        }
        WorkflowDefinition wf = routingService.resolveWorkflow(c)
                .orElseThrow(() -> new BusinessRuleException("No workflow configured for case type"));
        WorkflowStep first = stepRepo.findFirstByWorkflowIdOrderBySequenceNoAsc(wf.getWorkflowId())
                .orElseThrow(() -> new BusinessRuleException("Workflow has no steps"));

        boolean isResubmit = "REWORK_REQUIRED".equals(c.getStatusCode())
                || "CLARIFICATION_REQUIRED".equals(c.getStatusCode())
                || "MORE_INFO_REQUIRED".equals(c.getStatusCode());
        String previousStatus = c.getStatusCode();

        c.setWorkflowId(wf.getWorkflowId());
        c.setSubmittedOn(LocalDateTime.now());
        c.setSlaWarningSentOn(null);
        c.setVersionNumber(c.getVersionNumber() + 1);
        if (c.getPriorityLevel() == null) c.setPriorityLevel(PriorityResolver.NORMAL);
        if (isResubmit) c.setReworkCount(c.getReworkCount() + 1);

        // Advance through steps, skipping those whose condition is false OR whose resolver
        // yields no assignees (only if the step is marked optional).
        advanceToEligibleStep(c, first, null);

        recordHistory(c, "SUBMITTED", previousStatus, c.getStatusCode(),
                isResubmit ? "Case resubmitted (round " + c.getReworkCount() + ")" : "Case submitted");
        return c;
    }

    /** Cancel/Withdraw a case. Allowed in DRAFT, SUBMITTED, UNDER_REVIEW, PENDING_APPROVAL. */
    @Transactional
    public BusinessCase cancel(BusinessCase c, String reason) {
        String userId = SecurityUtil.currentUserId();
        Set<String> cancellable = Set.of("DRAFT", "SUBMITTED", "UNDER_REVIEW", "PENDING_APPROVAL",
                "CLARIFICATION_REQUIRED", "MORE_INFO_REQUIRED", "REWORK_REQUIRED", "ESCALATED");
        if (!cancellable.contains(c.getStatusCode()))
            throw new BusinessRuleException("Case cannot be cancelled from status: " + c.getStatusCode());
        if (!c.getRequestorUserId().equals(userId))
            throw new BusinessRuleException("Only the requestor can cancel this case");

        // Skip all pending assignments
        for (CaseAssignment a : assignmentRepo.findByCaseId(c.getCaseId())) {
            if ("PENDING".equals(a.getStatus())) {
                a.setStatus("SKIPPED");
                a.setDecisionComment("Case cancelled by requestor");
                a.setDecisionOn(LocalDateTime.now());
            }
        }
        String prev = c.getStatusCode();
        c.setStatusCode("CANCELLED");
        c.setClosedOn(LocalDateTime.now());
        c.setCurrentOwnerUserId(null);
        recordHistory(c, "CANCELLED", prev, "CANCELLED", reason == null ? "Cancelled by requestor" : reason);
        return c;
    }

    /** Apply an action by current actor (the principal user). */
    @Transactional
    public BusinessCase performAction(BusinessCase c, String action, String comment) {
        String userId = SecurityUtil.currentUserId();
        action = action.toUpperCase();

        // Check delegation: if current user is a delegate, the actor of record is delegator.
        UserDelegation deleg = delegationRepo.findActiveDelegationFor(userId, LocalDateTime.now()).orElse(null);
        String actingFor = deleg == null ? userId : deleg.getDelegatorUserId();

        // Find PENDING assignment for this user (or delegator) at the current step
        List<CaseAssignment> pending = assignmentRepo.findPendingByStep(c.getCaseId(), c.getCurrentStepId());
        CaseAssignment mine = pending.stream()
                .filter(a -> a.getAssignedUserId().equals(userId) || a.getAssignedUserId().equals(actingFor))
                .findFirst().orElse(null);

        WorkflowStep step = stepRepo.findById(c.getCurrentStepId())
                .orElseThrow(() -> new ResourceNotFoundException("WorkflowStep", c.getCurrentStepId()));

        // Allowed actions check
        if (step.getAllowedActions() != null && !step.getAllowedActions().isBlank()) {
            Set<String> allowed = new HashSet<>(List.of(step.getAllowedActions().toUpperCase().split(",")));
            if (!allowed.contains(action))
                throw new BusinessRuleException("Action " + action + " not allowed at step " + step.getStepName());
        }

        switch (action) {
            case "FORWARD", "APPROVE" -> approveOrForward(c, step, mine, userId, actingFor, comment, action);
            case "REJECT"             -> reject(c, step, mine, userId, actingFor, comment);
            case "REWORK"             -> rework(c, step, mine, userId, actingFor, comment);
            case "CLARIFICATION"      -> clarification(c, step, mine, userId, actingFor, comment);
            case "MORE_INFO"          -> moreInfo(c, step, mine, userId, actingFor, comment);
            case "ESCALATE"           -> escalate(c, step, comment);
            default -> throw new BusinessRuleException("Unknown action: " + action);
        }
        return c;
    }

    @Transactional
    public BusinessCase reassign(BusinessCase c, String toUserId, String reason) {
        List<CaseAssignment> pending = assignmentRepo.findPendingByStep(c.getCaseId(), c.getCurrentStepId());
        if (pending.isEmpty()) throw new BusinessRuleException("No pending assignment to reassign");
        CaseAssignment a = pending.get(0);
        a.setStatus("REASSIGNED");
        a.setDecisionComment("Reassigned: " + reason);
        a.setDecisionOn(LocalDateTime.now());

        CaseAssignment fresh = CaseAssignment.builder()
                .caseId(c.getCaseId()).stepId(a.getStepId()).stepSequence(a.getStepSequence())
                .assignedUserId(toUserId).assignedRole(a.getAssignedRole())
                .status("PENDING").slaDueOn(a.getSlaDueOn()).build();
        assignmentRepo.save(fresh);
        c.setCurrentOwnerUserId(toUserId);
        recordHistory(c, "REASSIGNED", c.getStatusCode(), c.getStatusCode(),
                "Reassigned to " + userName(toUserId) + (reason == null ? "" : " — " + reason));
        notificationService.send(toUserId, "ASSIGNMENT", "Case Assigned",
                "Case " + c.getCaseReferenceNo() + " assigned to you", c.getCaseId(), "/cases/" + c.getCaseId());
        return c;
    }

    /* ----------------------- Internal action handlers ----------------------- */

    private void approveOrForward(BusinessCase c, WorkflowStep step, CaseAssignment mine,
                                  String userId, String actingFor, String comment, String action) {
        if (mine == null) throw new BusinessRuleException("You are not assigned to this step");
        if (!"PENDING".equals(mine.getStatus()))
            throw new DuplicateActionException("You have already acted on this case");

        completeAssignment(mine, userId, actingFor, action, comment);

        // Determine if step is complete (parallel ANY/ALL semantics)
        if (!isStepComplete(c, step)) {
            // Wait for other parallel approvers
            recordHistory(c, action, c.getStatusCode(), c.getStatusCode(),
                    "Partial " + action.toLowerCase() + " by " + userName(actingFor) + ": " + comment);
            return;
        }

        // Move to next step or close
        WorkflowStep next = stepRepo.findFirstByWorkflowIdAndSequenceNoGreaterThanOrderBySequenceNoAsc(
                c.getWorkflowId(), step.getSequenceNo()).orElse(null);
        if (next == null) {
            // Final approval
            String prev = c.getStatusCode();
            c.setStatusCode("APPROVED");
            c.setClosedOn(LocalDateTime.now());
            c.setCurrentOwnerUserId(null);
            recordHistory(c, "APPROVED", prev, "APPROVED", comment);
            notifyRequestor(c, "Case Approved", "Your case " + c.getCaseReferenceNo() + " has been approved.");
        } else {
            String prev = c.getStatusCode();
            // The actor who just completed this step becomes the "previous actor" for
            // resolvers that cascade up the management chain.
            advanceToEligibleStep(c, next, actingFor);
            recordHistory(c, action, prev, c.getStatusCode(),
                    userName(actingFor) + " forwarded — now at " + currentStepName(c) + ": " + comment);
        }
    }

    private void reject(BusinessCase c, WorkflowStep step, CaseAssignment mine,
                        String userId, String actingFor, String comment) {
        if (mine == null) throw new BusinessRuleException("You are not assigned to this step");
        completeAssignment(mine, userId, actingFor, "REJECT", comment);
        // Reject is decisive: close the case, cancel sibling pending
        cancelSiblingPending(c, step);
        String prev = c.getStatusCode();
        c.setStatusCode("REJECTED");
        c.setClosedOn(LocalDateTime.now());
        c.setCurrentOwnerUserId(null);
        recordHistory(c, "REJECTED", prev, "REJECTED", comment);
        notifyRequestor(c, "Case Rejected", "Your case " + c.getCaseReferenceNo() + " was rejected.");
    }

    private void rework(BusinessCase c, WorkflowStep step, CaseAssignment mine,
                        String userId, String actingFor, String comment) {
        if (mine == null) throw new BusinessRuleException("You are not assigned to this step");
        completeAssignment(mine, userId, actingFor, "REWORK", comment);
        cancelSiblingPending(c, step);
        String prev = c.getStatusCode();
        c.setStatusCode("REWORK_REQUIRED");
        c.setCurrentOwnerUserId(c.getRequestorUserId());
        recordHistory(c, "REWORK_REQUESTED", prev, "REWORK_REQUIRED", comment);
        notifyRequestor(c, "Rework Required: " + c.getCaseReferenceNo(),
                "Your case requires changes. Reviewer note: " + comment);
    }

    private void clarification(BusinessCase c, WorkflowStep step, CaseAssignment mine,
                               String userId, String actingFor, String comment) {
        if (mine == null) throw new BusinessRuleException("You are not assigned to this step");
        completeAssignment(mine, userId, actingFor, "CLARIFICATION", comment);
        cancelSiblingPending(c, step);
        String prev = c.getStatusCode();
        c.setStatusCode("CLARIFICATION_REQUIRED");
        c.setCurrentOwnerUserId(c.getRequestorUserId());
        recordHistory(c, "CLARIFICATION_REQUESTED", prev, "CLARIFICATION_REQUIRED", comment);
        notifyRequestor(c, "Clarification Requested",
                "Case " + c.getCaseReferenceNo() + " needs clarification: " + comment);
    }

    private void moreInfo(BusinessCase c, WorkflowStep step, CaseAssignment mine,
                          String userId, String actingFor, String comment) {
        if (mine == null) throw new BusinessRuleException("You are not assigned to this step");
        completeAssignment(mine, userId, actingFor, "MORE_INFO", comment);
        cancelSiblingPending(c, step);
        String prev = c.getStatusCode();
        c.setStatusCode("MORE_INFO_REQUIRED");
        c.setCurrentOwnerUserId(c.getRequestorUserId());
        recordHistory(c, "MORE_INFO_REQUESTED", prev, "MORE_INFO_REQUIRED", comment);
        notifyRequestor(c, "More Information Requested",
                "Case " + c.getCaseReferenceNo() + " needs more information.");
    }

    private void escalate(BusinessCase c, WorkflowStep step, String comment) {
        escalateInternal(c, step, comment, "MANUAL");
    }

    /**
     * Real enterprise escalation logic. Reassigns to higher authority,
     * raises priority one level, resets SLA based on new priority,
     * and notifies the new owner + admins. Used by both manual escalate
     * action and the SLA scheduler.
     */
    @Transactional
    public void escalateInternal(BusinessCase c, WorkflowStep step, String comment, String trigger) {
        // 1. Cancel current pending assignments at this step (they're being reassigned)
        cancelSiblingPending(c, step);

        // 2. Determine escalation target role
        String targetRole = resolveEscalationRole(step);
        List<String> escalationTargets = userRoleRepo.findUserIdsByRoleName(targetRole);
        if (escalationTargets.isEmpty()) {
            // Fallback: all ADMINs
            escalationTargets = userRoleRepo.findUserIdsByRoleName("ADMIN");
        }
        if (escalationTargets.isEmpty()) {
            log.error("No escalation targets available for case {}", c.getCaseReferenceNo());
            recordHistory(c, "ESCALATION_FAILED", c.getStatusCode(), c.getStatusCode(),
                    "No users found for escalation role " + targetRole);
            return;
        }

        // 3. Raise priority one level
        String oldPriority = PriorityResolver.normalize(c.getPriorityLevel());
        String newPriority = PriorityResolver.raise(oldPriority);
        c.setPriorityLevel(newPriority);

        // 4. Reset SLA with priority-aware multiplier
        c.setSlaDueOn(slaService.computeDueDate(step, newPriority));
        c.setSlaWarningSentOn(null);

        // 5. Track escalation
        c.setEscalationLevel(c.getEscalationLevel() + 1);
        c.setLastEscalatedOn(LocalDateTime.now());
        String prev = c.getStatusCode();
        c.setStatusCode("ESCALATED");

        // 6. Create fresh assignment for the first escalation target
        String newOwner = escalationTargets.get(0);
        c.setCurrentOwnerUserId(newOwner);
        assignmentRepo.save(CaseAssignment.builder()
                .caseId(c.getCaseId()).stepId(step.getStepId()).stepSequence(step.getSequenceNo())
                .assignedUserId(newOwner).assignedRole(targetRole)
                .status("PENDING").slaDueOn(c.getSlaDueOn()).build());

        // 7. Audit + notify
        String detail = String.format("[%s] L%d → %s | %s priority", trigger,
                c.getEscalationLevel(), targetRole, newPriority);
        recordHistory(c, "ESCALATED", prev, "ESCALATED", detail + (comment == null ? "" : " — " + comment));

        notificationService.send(newOwner, "ESCALATION",
                "Escalated Case Assigned: " + c.getCaseReferenceNo(),
                "Case \"" + c.getTitle() + "\" escalated to you (" + newPriority + " priority, level "
                        + c.getEscalationLevel() + "). Trigger: " + trigger,
                c.getCaseId(), "/cases/" + c.getCaseId());

        // Notify admins for visibility
        userRoleRepo.findUserIdsByRoleName("ADMIN").stream()
                .filter(uid -> !uid.equals(newOwner))
                .forEach(uid -> notificationService.send(uid, "ESCALATION",
                        "Case Escalated: " + c.getCaseReferenceNo(),
                        "Trigger: " + trigger + " | Priority: " + newPriority + " | Level " + c.getEscalationLevel(),
                        c.getCaseId(), "/cases/" + c.getCaseId()));

        notifyRequestor(c, "Case Escalated: " + c.getCaseReferenceNo(),
                "Your case has been escalated for faster resolution. Trigger: " + trigger);
    }

    private String resolveEscalationRole(WorkflowStep step) {
        if (step.getEscalationRuleId() != null && !step.getEscalationRuleId().isBlank()) {
            return escalationRuleRepo.findById(step.getEscalationRuleId())
                    .map(r -> r.getEscalateToRole())
                    .filter(r -> r != null && !r.isBlank())
                    .orElse("ADMIN");
        }
        return "ADMIN";
    }

    /* ---------------------------- Helpers ---------------------------- */

    private void completeAssignment(CaseAssignment a, String userId, String actingFor, String decision, String comment) {
        a.setStatus("COMPLETED");
        a.setDecision(decision);
        a.setDecisionComment(comment);
        a.setDecisionOn(LocalDateTime.now());
        if (!userId.equals(actingFor)) a.setDelegatedFromUserId(actingFor);
    }

    private void cancelSiblingPending(BusinessCase c, WorkflowStep step) {
        for (CaseAssignment sib : assignmentRepo.findPendingByStep(c.getCaseId(), step.getStepId())) {
            sib.setStatus("SKIPPED");
            sib.setDecisionOn(LocalDateTime.now());
        }
    }

    /** ANY: at least one approve completes; ALL: every PENDING must be COMPLETED with positive decision. */
    private boolean isStepComplete(BusinessCase c, WorkflowStep step) {
        if (!step.isParallel()) return true;
        String strategy = step.getParallelStrategy() == null ? "ALL" : step.getParallelStrategy().toUpperCase();
        List<CaseAssignment> all = assignmentRepo.findByCaseIdAndStepId(c.getCaseId(), step.getStepId());
        if ("ANY".equals(strategy)) {
            // any one completed positively triggers step completion
            return all.stream().anyMatch(a -> "COMPLETED".equals(a.getStatus())
                    && (("APPROVE".equals(a.getDecision())) || "FORWARD".equals(a.getDecision())));
        }
        // ALL: nothing pending remaining
        return all.stream().noneMatch(a -> "PENDING".equals(a.getStatus()));
    }

    /**
     * Advance the case to the given step, skipping optional steps whose condition is false
     * or whose resolver yields no assignees. Updates currentStepId, statusCode, slaDueOn, and
     * creates assignments for the first step that is actually eligible.
     *
     * @param c                    the case
     * @param target               the step to try first
     * @param previousActorUserId  the user whose action triggered the advance (may be null at submit time)
     */
    private void advanceToEligibleStep(BusinessCase c, WorkflowStep target, String previousActorUserId) {
        StepConditionEvaluator.Context ctx = buildConditionContext(c);
        WorkflowStep cur = target;
        while (cur != null) {
            boolean conditionOk = StepConditionEvaluator.evaluate(cur.getConditionExpression(), ctx);

            if (!conditionOk) {
                if (cur.isOptional()) {
                    log.info("Step '{}' skipped — condition '{}' is false", cur.getStepName(), cur.getConditionExpression());
                    recordHistory(c, "STEP_SKIPPED", c.getStatusCode(), c.getStatusCode(),
                            "Skipped step '" + cur.getStepName() + "' — condition not met");
                    cur = stepRepo.findFirstByWorkflowIdAndSequenceNoGreaterThanOrderBySequenceNoAsc(
                            c.getWorkflowId(), cur.getSequenceNo()).orElse(null);
                    continue;
                }
                throw new BusinessRuleException(
                        "Required step '" + cur.getStepName() + "' is not applicable to this case (condition '"
                                + cur.getConditionExpression() + "' is false). Please revise workflow configuration.");
            }

            // Try to create assignments
            AssigneeResolutionService.Resolution res = assigneeResolver.resolve(c, cur, previousActorUserId);

            if (res.isEmpty()) {
                if (cur.isOptional()) {
                    log.info("Step '{}' skipped — no assignees ({})", cur.getStepName(), res.reason());
                    recordHistory(c, "STEP_SKIPPED", c.getStatusCode(), c.getStatusCode(),
                            "Skipped step '" + cur.getStepName() + "' — " + res.reason());
                    cur = stepRepo.findFirstByWorkflowIdAndSequenceNoGreaterThanOrderBySequenceNoAsc(
                            c.getWorkflowId(), cur.getSequenceNo()).orElse(null);
                    continue;
                }
                throw new BusinessRuleException(
                        "No assignee resolved for step '" + cur.getStepName() + "' using "
                                + res.resolverType() + " — " + res.reason());
            }

            // Commit the step
            c.setCurrentStepId(cur.getStepId());
            c.setStatusCode(stepStatus(cur));
            c.setSlaDueOn(slaService.computeDueDate(cur, c.getPriorityLevel()));
            persistAssignments(c, cur, res);
            return;
        }
        // No eligible step remaining → treat as approved.
        String prev = c.getStatusCode();
        c.setStatusCode("APPROVED");
        c.setClosedOn(LocalDateTime.now());
        c.setCurrentOwnerUserId(null);
        recordHistory(c, "APPROVED", prev, "APPROVED", "All remaining steps skipped — case auto-approved");
        notifyRequestor(c, "Case Approved", "Your case " + c.getCaseReferenceNo() + " has been approved.");
    }

    /** Persist assignments for a step using a pre-resolved assignee list. */
    private void persistAssignments(BusinessCase c, WorkflowStep step, AssigneeResolutionService.Resolution res) {
        List<String> userIds = res.userIds();
        c.setCurrentOwnerUserId(userIds.get(0));

        String role = step.getAssigneeResolverValue() != null && !step.getAssigneeResolverValue().isBlank()
                ? step.getAssigneeResolverValue()
                : (step.getApproverRole() != null ? step.getApproverRole() : res.resolverType().name());

        // For non-parallel: assign only the first user. For parallel: assign all.
        int limit = step.isParallel() ? userIds.size() : 1;
        for (int i = 0; i < limit; i++) {
            String uid = userIds.get(i);
            assignmentRepo.save(CaseAssignment.builder()
                    .caseId(c.getCaseId()).stepId(step.getStepId()).stepSequence(step.getSequenceNo())
                    .assignedUserId(uid).assignedRole(role)
                    .status("PENDING").slaDueOn(c.getSlaDueOn()).build());
            notificationService.send(uid, "ASSIGNMENT", step.getStepName() + " required",
                    "Case " + c.getCaseReferenceNo() + " requires your action", c.getCaseId(),
                    "/cases/" + c.getCaseId());
        }

        String fallbackNote = res.fallbacks().isEmpty() ? "" : " [fallbacks: " + String.join(",", res.fallbacks()) + "]";
        recordHistory(c, "ASSIGNED", c.getStatusCode(), c.getStatusCode(),
                "Step '" + step.getStepName() + "' assigned via " + res.resolverType()
                        + " (" + res.reason() + "), " + userIds.size() + " user(s)" + fallbackNote);
    }

    /** Build a case-scoped context for condition evaluation. Resolves codes from master data. */
    private StepConditionEvaluator.Context buildConditionContext(BusinessCase c) {
        String categoryCode = c.getCategoryId() == null ? null
                : categoryRepo.findById(c.getCategoryId()).map(cat -> cat.getCategoryCode()).orElse(null);
        String caseTypeCode = c.getCaseTypeId() == null ? null
                : caseTypeRepo.findById(c.getCaseTypeId()).map(t -> t.getTypeCode()).orElse(null);
        String deptCode = c.getDepartmentId() == null ? null
                : departmentRepo.findById(c.getDepartmentId()).map(d -> d.getDepartmentCode()).orElse(null);
        String buCode = c.getBusinessUnitId() == null ? null
                : businessUnitRepo.findById(c.getBusinessUnitId()).map(b -> b.getBusinessUnitCode()).orElse(null);
        return new StepConditionEvaluator.Context(
                c.getEstimatedCost(), categoryCode, caseTypeCode, deptCode, buCode,
                c.getPriorityLevel(), c.getStatusCode(), c.getReworkCount());
    }

    /** Backwards-compatible entry point retained for callers that don't track a previous actor. */
    private void createAssignmentsForStep(BusinessCase c, WorkflowStep step) {
        AssigneeResolutionService.Resolution res = assigneeResolver.resolve(c, step, null);
        if (res.isEmpty()) {
            throw new BusinessRuleException("No assignee resolved for step '" + step.getStepName()
                    + "' using " + res.resolverType() + " — " + res.reason());
        }
        persistAssignments(c, step, res);
    }

    private String currentStepName(BusinessCase c) {
        if (c.getCurrentStepId() == null) return "(closed)";
        return stepRepo.findById(c.getCurrentStepId()).map(WorkflowStep::getStepName).orElse(c.getCurrentStepId());
    }

    private String stepStatus(WorkflowStep step) {
        return switch (step.getApprovalType().toLowerCase()) {
            case "review"        -> "UNDER_REVIEW";
            case "finalapproval" -> "PENDING_APPROVAL";
            default              -> "PENDING_APPROVAL";
        };
    }

    private void recordHistory(BusinessCase c, String action, String from, String to, String comment) {
        historyRepo.save(CaseHistory.builder()
                .caseId(c.getCaseId()).actionType(action).actorUserId(SecurityUtil.currentUserIdOrSystem())
                .fromStatus(from).toStatus(to).comment(comment).actionOn(LocalDateTime.now()).build());
        auditService.log(action, "BusinessCase", c.getCaseId(), comment);
    }

    private void notifyRequestor(BusinessCase c, String title, String message) {
        notificationService.send(c.getRequestorUserId(), "INFO", title, message, c.getCaseId(),
                "/cases/" + c.getCaseId());
    }

    private String userName(String uid) {
        return userRepo.findById(uid).map(u -> u.getFullName()).orElse(uid);
    }
}
