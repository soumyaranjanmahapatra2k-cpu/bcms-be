package com.bcms.modules.workflow.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "workflow_definition")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class WorkflowDefinition extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "workflow_id", length = 36, updatable = false, nullable = false)
    private String workflowId;

    @Column(name = "workflow_name", length = 150, nullable = false)
    private String workflowName;

    @Column(name = "case_type_id", length = 36, nullable = false)
    private String caseTypeId;

    @Column(name = "version", nullable = false)
    private int version;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
