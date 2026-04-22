package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/**
 * Per-user assignment for a workflow step. Drives parallel approvals,
 * routing visibility, and individual decision tracking.
 */
@Entity
@Table(name = "case_assignment", indexes = {
        @Index(name = "idx_ca_case", columnList = "case_id"),
        @Index(name = "idx_ca_user", columnList = "assigned_user_id"),
        @Index(name = "idx_ca_status", columnList = "status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseAssignment extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "assignment_id", length = 36, updatable = false, nullable = false)
    private String assignmentId;

    @Column(name = "case_id", length = 36, nullable = false)
    private String caseId;

    @Column(name = "step_id", length = 36, nullable = false)
    private String stepId;

    @Column(name = "step_sequence")
    private Integer stepSequence;

    @Column(name = "assigned_user_id", length = 36, nullable = false)
    private String assignedUserId;

    @Column(name = "assigned_role", length = 80)
    private String assignedRole;

    @Column(name = "status", length = 20, nullable = false)
    private String status; // PENDING, COMPLETED, SKIPPED, REASSIGNED

    @Column(name = "decision", length = 30)
    private String decision; // FORWARD, APPROVE, REJECT, MORE_INFO, REWORK, CLARIFICATION

    @Column(name = "decision_comment", columnDefinition = "TEXT")
    private String decisionComment;

    @Column(name = "decision_on")
    private LocalDateTime decisionOn;

    @Column(name = "delegated_from_user_id", length = 36)
    private String delegatedFromUserId;

    @Column(name = "sla_due_on")
    private LocalDateTime slaDueOn;
}
