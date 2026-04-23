package com.bcms.modules.workflow.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.modules.workflow.entity.RoutingRule;
import com.bcms.modules.workflow.entity.WorkflowDefinition;
import com.bcms.modules.workflow.entity.WorkflowStep;
import com.bcms.modules.workflow.repository.RoutingRuleRepository;
import com.bcms.modules.workflow.repository.WorkflowDefinitionRepository;
import com.bcms.modules.workflow.repository.WorkflowStepRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/workflow")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class WorkflowAdminController {

    private final WorkflowDefinitionRepository wfRepo;
    private final WorkflowStepRepository stepRepo;
    private final RoutingRuleRepository ruleRepo;

    /* ──── Workflow Definitions ──── */

    @GetMapping("/definitions")
    public ApiResponse<List<WorkflowDefinition>> definitions() { return ApiResponse.ok(wfRepo.findAll()); }

    @GetMapping("/definitions/{id}")
    public ApiResponse<WorkflowDefinition> getDefinition(@PathVariable String id) {
        return ApiResponse.ok(wfRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workflow", id)));
    }

    @PostMapping("/definitions")
    public ApiResponse<WorkflowDefinition> create(@RequestBody WorkflowDefinition wf) {
        if (wf.getWorkflowName() == null || wf.getWorkflowName().isBlank())
            throw new BusinessRuleException("Workflow name is required");
        if (wf.getCaseTypeId() == null)
            throw new BusinessRuleException("Case type is required");
        wf.setVersion(1);
        wf.setActiveFlag(true);
        return ApiResponse.ok("Created", wfRepo.save(wf));
    }

    @PutMapping("/definitions/{id}")
    public ApiResponse<WorkflowDefinition> updateDefinition(@PathVariable String id, @RequestBody Map<String, Object> body) {
        WorkflowDefinition wf = wfRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workflow", id));
        if (body.containsKey("workflowName")) wf.setWorkflowName((String) body.get("workflowName"));
        if (body.containsKey("activeFlag")) wf.setActiveFlag((Boolean) body.get("activeFlag"));
        if (body.containsKey("caseTypeId")) wf.setCaseTypeId(((Number) body.get("caseTypeId")).longValue());
        return ApiResponse.ok("Updated", wfRepo.save(wf));
    }

    @DeleteMapping("/definitions/{id}")
    public ApiResponse<Void> deleteDefinition(@PathVariable String id) {
        WorkflowDefinition wf = wfRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workflow", id));
        if (wf.isActiveFlag()) throw new BusinessRuleException("Cannot delete an active workflow. Deactivate it first.");
        List<WorkflowStep> steps = stepRepo.findByWorkflowIdOrderBySequenceNoAsc(id);
        stepRepo.deleteAll(steps);
        wfRepo.delete(wf);
        return ApiResponse.ok("Deleted", null);
    }

    /* ──── Workflow Steps ──── */

    @GetMapping("/definitions/{id}/steps")
    public ApiResponse<List<WorkflowStep>> steps(@PathVariable String id) {
        return ApiResponse.ok(stepRepo.findByWorkflowIdOrderBySequenceNoAsc(id));
    }

    @PostMapping("/definitions/{id}/steps")
    public ApiResponse<WorkflowStep> addStep(@PathVariable String id, @RequestBody WorkflowStep step) {
        wfRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Workflow", id));
        if (step.getStepName() == null || step.getStepName().isBlank())
            throw new BusinessRuleException("Step name is required");
        step.setWorkflowId(id);
        return ApiResponse.ok("Step added", stepRepo.save(step));
    }

    @PutMapping("/steps/{stepId}")
    public ApiResponse<WorkflowStep> updateStep(@PathVariable String stepId, @RequestBody Map<String, Object> body) {
        WorkflowStep step = stepRepo.findById(stepId).orElseThrow(() -> new ResourceNotFoundException("Step", stepId));
        if (body.containsKey("stepName")) step.setStepName((String) body.get("stepName"));
        if (body.containsKey("sequenceNo")) step.setSequenceNo(((Number) body.get("sequenceNo")).intValue());
        if (body.containsKey("approvalType")) step.setApprovalType((String) body.get("approvalType"));
        if (body.containsKey("approverRole")) step.setApproverRole((String) body.get("approverRole"));
        if (body.containsKey("slaHours")) step.setSlaHours(body.get("slaHours") != null ? ((Number) body.get("slaHours")).intValue() : null);
        if (body.containsKey("parallel")) step.setParallel((Boolean) body.get("parallel"));
        if (body.containsKey("parallelStrategy")) step.setParallelStrategy((String) body.get("parallelStrategy"));
        if (body.containsKey("allowedActions")) step.setAllowedActions((String) body.get("allowedActions"));
        if (body.containsKey("assigneeResolverType")) step.setAssigneeResolverType((String) body.get("assigneeResolverType"));
        if (body.containsKey("assigneeResolverValue")) step.setAssigneeResolverValue((String) body.get("assigneeResolverValue"));
        if (body.containsKey("conditionExpression")) step.setConditionExpression((String) body.get("conditionExpression"));
        if (body.containsKey("optional")) step.setOptional((Boolean) body.get("optional"));
        if (body.containsKey("cascadeManager")) step.setCascadeManager((Boolean) body.get("cascadeManager"));
        return ApiResponse.ok("Updated", stepRepo.save(step));
    }

    @DeleteMapping("/steps/{stepId}")
    public ApiResponse<Void> deleteStep(@PathVariable String stepId) {
        stepRepo.findById(stepId).orElseThrow(() -> new ResourceNotFoundException("Step", stepId));
        stepRepo.deleteById(stepId);
        return ApiResponse.ok("Deleted", null);
    }

    /* ──── Routing Rules ──── */

    @GetMapping("/routing-rules")
    public ApiResponse<List<RoutingRule>> rules() {
        return ApiResponse.ok(ruleRepo.findByActiveFlagTrueOrderByPriorityOrderAsc());
    }

    @GetMapping("/routing-rules/all")
    public ApiResponse<List<RoutingRule>> allRules() { return ApiResponse.ok(ruleRepo.findAll()); }

    @PostMapping("/routing-rules")
    public ApiResponse<RoutingRule> createRule(@RequestBody RoutingRule rule) {
        if (rule.getWorkflowId() == null || rule.getWorkflowId().isBlank())
            throw new BusinessRuleException("Workflow is required for a routing rule");
        wfRepo.findById(rule.getWorkflowId()).orElseThrow(() ->
                new BusinessRuleException("Referenced workflow does not exist"));
        if (rule.getPriorityOrder() <= 0) rule.setPriorityOrder(1);
        rule.setActiveFlag(true);
        return ApiResponse.ok("Created", ruleRepo.save(rule));
    }

    @PutMapping("/routing-rules/{id}")
    public ApiResponse<RoutingRule> updateRule(@PathVariable String id, @RequestBody Map<String, Object> body) {
        RoutingRule rule = ruleRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Routing Rule", id));
        if (body.containsKey("ruleName")) rule.setRuleName((String) body.get("ruleName"));
        if (body.containsKey("workflowId")) {
            String wfId = (String) body.get("workflowId");
            wfRepo.findById(wfId).orElseThrow(() -> new BusinessRuleException("Referenced workflow does not exist"));
            rule.setWorkflowId(wfId);
        }
        if (body.containsKey("caseTypeId")) rule.setCaseTypeId(((Number) body.get("caseTypeId")).longValue());
        if (body.containsKey("categoryId")) rule.setCategoryId(((Number) body.get("categoryId")).longValue());
        if (body.containsKey("departmentId")) rule.setDepartmentId(((Number) body.get("departmentId")).longValue());
        if (body.containsKey("businessUnitId")) rule.setBusinessUnitId(((Number) body.get("businessUnitId")).longValue());
        if (body.containsKey("priorityOrder")) rule.setPriorityOrder(((Number) body.get("priorityOrder")).intValue());
        if (body.containsKey("activeFlag")) rule.setActiveFlag((Boolean) body.get("activeFlag"));
        return ApiResponse.ok("Updated", ruleRepo.save(rule));
    }

    @DeleteMapping("/routing-rules/{id}")
    public ApiResponse<Void> deleteRule(@PathVariable String id) {
        ruleRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Routing Rule", id));
        ruleRepo.deleteById(id);
        return ApiResponse.ok("Deleted", null);
    }
}
