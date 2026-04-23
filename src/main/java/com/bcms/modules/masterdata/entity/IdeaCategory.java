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
    name = "idea_category",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_category_name", columnNames = "category_name"),
        @UniqueConstraint(name = "uk_category_code", columnNames = "category_code")
    },
    indexes = {
        @Index(name = "idx_category_code", columnList = "category_code"),
        @Index(name = "idx_category_active", columnList = "is_active"),
        @Index(name = "idx_category_source_type", columnList = "source_type")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class IdeaCategory extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "category_name", length = 120, nullable = false)
    private String categoryName;

    @Column(name = "category_code", length = 50, nullable = false, unique = true)
    private String categoryCode;

    @Column(name = "category_description", length = 255)
    private String categoryDescription;

    @Column(name = "source_type", length = 30, nullable = false)
    private String sourceType;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords;

    /** Role name of the functional team that owns this category (e.g. INFRA_TEAM, FINANCE_TEAM). */
    @Column(name = "functional_team_role", length = 80)
    private String functionalTeamRole;
}