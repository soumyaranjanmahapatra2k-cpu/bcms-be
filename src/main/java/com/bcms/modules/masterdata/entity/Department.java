package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "department_master", uniqueConstraints = @UniqueConstraint(name = "uk_department_name", columnNames = "department_name"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Department extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "department_id", length = 36, updatable = false, nullable = false)
    private String departmentId;

    @Column(name = "department_name", length = 120, nullable = false)
    private String departmentName;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
