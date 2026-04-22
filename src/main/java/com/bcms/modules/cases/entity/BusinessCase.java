package com.bcms.modules.cases.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "business_case",
        uniqueConstraints = @UniqueConstraint(name = "uk_case_reference", columnNames = "case_reference_no"),
        indexes = {
                @Index(name = "idx_case_status", columnList = "status_code"),
                @Index(name = "idx_case_requestor", columnList = "requestor_user_id"),
                @Index(name = "idx_case_dept", columnList = "department_id"),
                @Index(name = "idx_case_type", columnList = "case_type_id")
        })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessCase extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "case_id", length = 36, updatable = false, nullable = false)
    private String caseId;

    @Column(name = "case_reference_no", length = 40, nullable = false)
    private String caseReferenceNo;

    @Column(name = "title", length = 250, nullable = false)
    private String title;

    @Column(name = "summary", length = 1000, nullable = false)
    private String summary;

    @Column(name = "case_type_id", length = 36, nullable = false)
    private String caseTypeId;

    @Column(name = "department_id", length = 36, nullable = false)
    private String departmentId;

    @Column(name = "business_unit_id", length = 36, nullable = false)
    private String businessUnitId;

    @Column(name = "category_id", length = 36)
    private String categoryId;

    @Column(name = "category_source", length = 20)
    private String categorySource; // AI, Manual

    @Column(name = "ai_confidence_score")
    private Integer aiConfidenceScore;

    @Column(name = "business_justification", columnDefinition = "TEXT", nullable = false)
    private String businessJustification;

    @Column(name = "estimated_cost", precision = 18, scale = 2)
    private BigDecimal estimatedCost;

    @Column(name = "expected_benefit", length = 500, nullable = false)
    private String expectedBenefit;

    @Column(name = "risk_assessment", columnDefinition = "TEXT")
    private String riskAssessment;

    @Column(name = "requestor_user_id", length = 36, nullable = false)
    private String requestorUserId;

    @Column(name = "current_owner_user_id", length = 36)
    private String currentOwnerUserId;

    @Column(name = "status_code", length = 40, nullable = false)
    private String statusCode;

    @Column(name = "workflow_id", length = 36)
    private String workflowId;

    @Column(name = "current_step_id", length = 36)
    private String currentStepId;

    @Column(name = "submitted_on")
    private LocalDateTime submittedOn;

    @Column(name = "closed_on")
    private LocalDateTime closedOn;

    @Column(name = "sla_due_on")
    private LocalDateTime slaDueOn;

    @Column(name = "version_number", nullable = false)
    private int versionNumber;

    @Column(name = "content_hash", length = 64)
    private String contentHash;

    /** Business priority. LOW / NORMAL / HIGH / URGENT — auto-raised by escalation. */
    @Column(name = "priority_level", length = 20)
    private String priorityLevel;

    /** Number of times this case has been escalated (manual + automatic). */
    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel;

    /** Timestamp of last escalation (manual or auto from SLA breach). */
    @Column(name = "last_escalated_on")
    private LocalDateTime lastEscalatedOn;

    /** Timestamp when AT_RISK warning was last dispatched (prevents duplicate spam). */
    @Column(name = "sla_warning_sent_on")
    private LocalDateTime slaWarningSentOn;

    /** Number of REWORK rounds this case has been through. */
    @Column(name = "rework_count", nullable = false)
    private int reworkCount;
}
