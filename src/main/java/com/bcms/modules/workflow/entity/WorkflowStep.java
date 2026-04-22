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
}
