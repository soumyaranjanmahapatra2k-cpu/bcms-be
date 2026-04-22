package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "idea_category", uniqueConstraints = @UniqueConstraint(name = "uk_category_name", columnNames = "category_name"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IdeaCategory extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "category_id", length = 36, updatable = false, nullable = false)
    private String categoryId;

    @Column(name = "category_name", length = 120, nullable = false)
    private String categoryName;

    @Column(name = "source_type", length = 20, nullable = false)
    private String sourceType; // AI, Manual, Hybrid

    @Column(name = "admin_override_flag", nullable = false)
    private boolean adminOverrideFlag;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;

    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords;
}
