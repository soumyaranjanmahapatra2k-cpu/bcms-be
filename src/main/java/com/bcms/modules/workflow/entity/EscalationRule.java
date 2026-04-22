package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "escalation_rule")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EscalationRule extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "escalation_rule_id", length = 36, updatable = false, nullable = false)
    private String escalationRuleId;

    @Column(name = "trigger_type", length = 30, nullable = false)
    private String triggerType; // SLA_BREACH, MANUAL, PRIORITY_RULE

    @Column(name = "sla_hours")
    private Integer slaHours;

    @Column(name = "escalate_to_role", length = 80, nullable = false)
    private String escalateToRole;

    @Column(name = "escalation_level", nullable = false)
    private int escalationLevel;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
