package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
    name = "department_master",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_department_name", columnNames = "department_name"),
        @UniqueConstraint(name = "uk_department_code", columnNames = "department_code")
    },
    indexes = {
        @Index(name = "idx_department_code", columnList = "department_code"),
        @Index(name = "idx_department_active", columnList = "is_active")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class Department extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "department_id")
    private Long departmentId;

    @Column(name = "department_name", length = 120, nullable = false)
    private String departmentName;

    @Column(name = "department_code", length = 50, nullable = false, unique = true)
    private String departmentCode;

    @Column(name = "department_description", length = 255)
    private String departmentDescription;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /** User ID of the department head. Nullable — fallback is users with is_department_head=TRUE in this dept. */
    @Column(name = "head_user_id", length = 36)
    private String headUserId;
}