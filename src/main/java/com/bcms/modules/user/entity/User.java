package com.bcms.modules.user.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "app_user", uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_employee_code", columnNames = "employee_code")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {
    @Id
    @UuidGenerator
    @Column(name = "user_id", length = 36, nullable = false, updatable = false)
    private String userId;

    @Column(name = "employee_code", length = 50)
    private String employeeCode;

    @Column(name = "full_name", length = 150, nullable = false)
    private String fullName;

    @Column(name = "email", length = 150, nullable = false)
    private String email;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(name = "business_unit_id", nullable = false)
    private Long businessUnitId;

    @Column(name = "status", length = 20, nullable = false)
    private String status; // Active, Inactive, Locked, Suspended

    /** Reporting manager (self-FK to another app_user). Nullable. */
    @Column(name = "manager_user_id", length = 36)
    private String managerUserId;

    /** Marks this user as head of their department (denormalized for fast lookup). */
    @Column(name = "is_department_head", nullable = false)
    private boolean departmentHead;

    @Column(name = "job_title", length = 100)
    private String jobTitle;
}
