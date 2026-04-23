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
    name = "business_case_type",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_case_type_name", columnNames = "type_name"),
        @UniqueConstraint(name = "uk_case_type_code", columnNames = "type_code")
    },
    indexes = {
        @Index(name = "idx_case_type_code", columnList = "type_code"),
        @Index(name = "idx_case_type_active", columnList = "is_active")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class CaseType extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "case_type_id")
    private Long caseTypeId;

    @Column(name = "type_name", length = 120, nullable = false)
    private String typeName;

    @Column(name = "type_code", length = 50, nullable = false, unique = true)
    private String typeCode;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    /** Role name of the functional team for this case type (fallback when category has no functional team). */
    @Column(name = "functional_team_role", length = 80)
    private String functionalTeamRole;
}