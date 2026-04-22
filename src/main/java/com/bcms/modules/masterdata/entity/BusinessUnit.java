package com.bcms.modules.masterdata.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "business_unit_master", uniqueConstraints = @UniqueConstraint(name = "uk_bu_name", columnNames = "business_unit_name"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BusinessUnit extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "business_unit_id", length = 36, updatable = false, nullable = false)
    private String businessUnitId;

    @Column(name = "business_unit_name", length = 120, nullable = false)
    private String businessUnitName;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
