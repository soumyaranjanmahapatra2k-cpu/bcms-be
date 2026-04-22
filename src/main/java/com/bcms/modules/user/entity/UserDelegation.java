package com.bcms.modules.user.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

/**
 * Delegation: user A delegates to user B for a date range.
 * When B acts on a case during this window, A is recorded as the principal.
 */
@Entity
@Table(name = "user_delegation")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDelegation extends BaseEntity {
    @Id
    @UuidGenerator
    @Column(name = "delegation_id", length = 36, nullable = false, updatable = false)
    private String delegationId;

    @Column(name = "delegator_user_id", length = 36, nullable = false)
    private String delegatorUserId;

    @Column(name = "delegate_user_id", length = 36, nullable = false)
    private String delegateUserId;

    @Column(name = "effective_from", nullable = false)
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to", nullable = false)
    private LocalDateTime effectiveTo;

    @Column(name = "reason", length = 255)
    private String reason;

    @Column(name = "active_flag", nullable = false)
    private boolean activeFlag;
}
