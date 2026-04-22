package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "case_history", indexes = @Index(name = "idx_hist_case", columnList = "case_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseHistory extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "history_id", length = 36, updatable = false, nullable = false)
    private String historyId;

    @Column(name = "case_id", length = 36, nullable = false)
    private String caseId;

    @Column(name = "action_type", length = 50, nullable = false)
    private String actionType; // CREATED, SUBMITTED, FORWARDED, APPROVED, REJECTED, REWORK, CLARIFICATION_REQUESTED, ESCALATED, COMMENT, REASSIGNED

    @Column(name = "actor_user_id", length = 36, nullable = false)
    private String actorUserId;

    @Column(name = "from_status", length = 40)
    private String fromStatus;

    @Column(name = "to_status", length = 40)
    private String toStatus;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "action_on", nullable = false)
    private LocalDateTime actionOn;
}
