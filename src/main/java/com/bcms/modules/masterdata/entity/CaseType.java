package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "business_case_type", uniqueConstraints = @UniqueConstraint(name = "uk_case_type_name", columnNames = "type_name"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseType extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "case_type_id", length = 36, updatable = false, nullable = false)
    private String caseTypeId;

    @Column(name = "type_name", length = 120, nullable = false)
    private String typeName;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
