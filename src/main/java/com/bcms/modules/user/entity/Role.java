package com.bcms.modules.user.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "role_master", uniqueConstraints = @UniqueConstraint(name = "uk_role_name", columnNames = "role_name"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {
    @Id
    @UuidGenerator
    @Column(name = "role_id", length = 36, nullable = false, updatable = false)
    private String roleId;

    @Column(name = "role_name", length = 80, nullable = false)
    private String roleName;

    @Column(name = "role_description", length = 255)
    private String roleDescription;
}
