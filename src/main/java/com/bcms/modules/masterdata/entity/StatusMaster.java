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
    name = "status_master",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_status_code", columnNames = "status_code")
    },
    indexes = {
        @Index(name = "idx_status_code", columnList = "status_code"),
        @Index(name = "idx_status_active", columnList = "is_active"),
        @Index(name = "idx_status_display_order", columnList = "display_order")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class StatusMaster extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "status_id")
    private Long statusId;

    @Column(name = "status_code", length = 40, nullable = false, unique = true)
    private String statusCode;

    @Column(name = "display_name", length = 120, nullable = false)
    private String displayName;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "is_terminal", nullable = false)
    private Boolean isTerminal = false;

    @Column(name = "display_order", nullable = false)
    private Integer displayOrder;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
}