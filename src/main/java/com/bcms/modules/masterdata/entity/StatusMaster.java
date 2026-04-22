package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "status_master", uniqueConstraints = @UniqueConstraint(name = "uk_status_code", columnNames = "status_code"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StatusMaster extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "status_id", length = 36, updatable = false, nullable = false)
    private String statusId;

    @Column(name = "status_code", length = 40, nullable = false)
    private String statusCode;

    @Column(name = "status_name", length = 80, nullable = false)
    private String statusName;

    @Column(name = "status_category", length = 50, nullable = false)
    private String statusCategory;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;
}
