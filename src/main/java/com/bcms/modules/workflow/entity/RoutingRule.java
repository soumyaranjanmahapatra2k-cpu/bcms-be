package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;

@Entity
@Table(name = "routing_rule", indexes = {
        @Index(name = "idx_rr_priority", columnList = "priority_order"),
        @Index(name = "idx_rr_active", columnList = "active_flag")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoutingRule extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "routing_rule_id", length = 36, updatable = false, nullable = false)
    private String routingRuleId;

    @Column(name = "rule_name", length = 150)
    private String ruleName;

    @Column(name = "rule_description", length = 255)
    private String ruleDescription;

    @Column(name = "workflow_id", length = 36, nullable = false)
    private String workflowId;

    @Column(name = "case_type_id", length = 36)
    private String caseTypeId;

    @Column(name = "category_id", length = 36)
    private String categoryId;

    @Column(name = "department_id", length = 36)
    private String departmentId;

    @Column(name = "business_unit_id", length = 36)
    private String businessUnitId;

    @Column(name = "cost_from", precision = 18, scale = 2)
    private BigDecimal costFrom;

    @Column(name = "cost_to", precision = 18, scale = 2)
    private BigDecimal costTo;

    @Column(name = "priority_order", nullable = false)
    private int priorityOrder;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
