package com.bcms.modules.workflow.service;

import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.workflow.entity.RoutingRule;
import com.bcms.modules.workflow.entity.WorkflowDefinition;
import com.bcms.modules.workflow.repository.RoutingRuleRepository;
import com.bcms.modules.workflow.repository.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RoutingService {

    private final RoutingRuleRepository ruleRepo;
    private final WorkflowDefinitionRepository workflowRepo;

    /**
     * Pick the first matching routing rule by priority, falling back to the
     * default workflow for the case type if no rule matches.
     */
    public Optional<WorkflowDefinition> resolveWorkflow(BusinessCase c) {
        RoutingRule match = ruleRepo.findByActiveFlagTrueOrderByPriorityOrderAsc().stream()
                .sorted(Comparator.comparingInt(RoutingRule::getPriorityOrder))
                .filter(r -> matches(r, c))
                .findFirst().orElse(null);

        if (match != null) {
            log.info("Routing rule '{}' matched for case {}", match.getRuleName(), c.getCaseReferenceNo());
            return workflowRepo.findById(match.getWorkflowId());
        }
        return workflowRepo.findFirstByCaseTypeIdAndActiveFlagTrueOrderByVersionDesc(c.getCaseTypeId());
    }

    private boolean matches(RoutingRule r, BusinessCase c) {
        if (r.getCaseTypeId() != null && !r.getCaseTypeId().equals(c.getCaseTypeId())) return false;
        if (r.getCategoryId() != null && !r.getCategoryId().equals(c.getCategoryId())) return false;
        if (r.getDepartmentId() != null && !r.getDepartmentId().equals(c.getDepartmentId())) return false;
        if (r.getBusinessUnitId() != null && !r.getBusinessUnitId().equals(c.getBusinessUnitId())) return false;
        BigDecimal cost = c.getEstimatedCost() == null ? BigDecimal.ZERO : c.getEstimatedCost();
        if (r.getCostFrom() != null && cost.compareTo(r.getCostFrom()) < 0) return false;
        if (r.getCostTo()   != null && cost.compareTo(r.getCostTo())   > 0) return false;
        return true;
    }
}
