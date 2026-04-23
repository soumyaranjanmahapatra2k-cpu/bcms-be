package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "workflow_step", indexes = {
        @Index(name = "idx_step_workflow", columnList = "workflow_id"),
        @Index(name = "idx_step_seq", columnList = "workflow_id, sequence_no")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkflowStep extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "step_id", length = 36, updatable = false, nullable = false)
    private String stepId;

    @Column(name = "workflow_id", length = 36, nullable = false)
    private String workflowId;

    @Column(name = "step_name", length = 120, nullable = false)
    private String stepName;

    @Column(name = "sequence_no", nullable = false)
    private int sequenceNo;

    @Column(name = "approval_type", length = 20, nullable = false)
    private String approvalType; // Review, Approval, FinalApproval

    @Column(name = "is_parallel", nullable = false)
    private boolean parallel;

    @Column(name = "parallel_strategy", length = 10)
    private String parallelStrategy; // ANY, ALL

    @Column(name = "parallel_group_code", length = 40)
    private String parallelGroupCode;

    @Column(name = "approver_role", length = 80)
    private String approverRole; // role name to look up users

    @Column(name = "sla_hours")
    private Integer slaHours;

    @Column(name = "escalation_rule_id", length = 36)
    private String escalationRuleId;

    @Column(name = "allowed_actions", length = 500)
    private String allowedActions;

    /**
     * How to resolve who should act at this step. See AssigneeResolverType enum:
     * REPORTING_MANAGER, DEPARTMENT_HEAD, BUSINESS_UNIT_HEAD,
     * ROLE_IN_DEPARTMENT, ROLE_IN_BUSINESS_UNIT, ROLE_GLOBAL,
     * FUNCTIONAL_TEAM, USER_DIRECT.
     * Defaults to ROLE_GLOBAL for backwards compatibility.
     */
    @Column(name = "assignee_resolver_type", length = 40, nullable = false)
    @Builder.Default
    private String assigneeResolverType = "ROLE_GLOBAL";

    /**
     * Argument for the resolver. Meaning depends on resolver type:
     *  - role name for ROLE_IN_DEPARTMENT / ROLE_IN_BUSINESS_UNIT / ROLE_GLOBAL
     *  - CSV of user-ids for USER_DIRECT
     *  - optional role override for FUNCTIONAL_TEAM
     *  - ignored for REPORTING_MANAGER / DEPARTMENT_HEAD / BUSINESS_UNIT_HEAD
     */
    @Column(name = "assignee_resolver_value", length = 255)
    private String assigneeResolverValue;

    /**
     * Optional expression evaluated against the case. Step is skipped (if optional)
     * or fails (if required) when the expression is false.
     * Grammar: atom (AND|OR atom)*, atom = identifier (==|!=|>|<|>=|<=|IN) value
     * Identifiers: estimatedCost, categoryCode, caseTypeCode, departmentCode,
     *              businessUnitCode, priorityLevel, status, reworkCount.
     */
    @Column(name = "condition_expression", length = 500)
    private String conditionExpression;

    /** If true, step is skipped (with history entry) when condition is false or no assignee resolved. */
    @Column(name = "is_optional", nullable = false)
    private boolean optional;

    /**
     * If true and resolver = REPORTING_MANAGER, resolve to the manager of the previous
     * step's actor rather than the case requestor's manager. Enables ladder-style approval.
     */
    @Column(name = "cascade_manager", nullable = false)
    private boolean cascadeManager;
}
