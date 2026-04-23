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
    name = "business_unit_master",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_bu_name", columnNames = "business_unit_name"),
        @UniqueConstraint(name = "uk_bu_code", columnNames = "business_unit_code")
    },
    indexes = {
        @Index(name = "idx_bu_code", columnList = "business_unit_code"),
        @Index(name = "idx_bu_active", columnList = "is_active")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class BusinessUnit extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "business_unit_id")
    private Long businessUnitId;

    @Column(name = "business_unit_name", length = 120, nullable = false)
    private String businessUnitName;

    @Column(name = "business_unit_code", length = 50, nullable = false, unique = true)
    private String businessUnitCode;

    @Column(name = "business_unit_description", length = 255)
    private String businessUnitDescription;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /** User ID of the business unit head. Nullable. */
    @Column(name = "head_user_id", length = 36)
    private String headUserId;
}