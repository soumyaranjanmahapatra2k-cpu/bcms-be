package com.bcms.modules.notification.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "notification", indexes = {
        @Index(name = "idx_notif_user", columnList = "recipient_user_id"),
        @Index(name = "idx_notif_read", columnList = "is_read")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "notification_id", length = 36, updatable = false, nullable = false)
    private String notificationId;

    @Column(name = "recipient_user_id", length = 36, nullable = false)
    private String recipientUserId;

    @Column(name = "case_id", length = 36)
    private String caseId;

    @Column(name = "type", length = 30, nullable = false)
    private String type; // ASSIGNMENT, CLARIFICATION, APPROVAL, ESCALATION, REWORK, MORE_INFO, INFO

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "message", length = 1000, nullable = false)
    private String message;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "link_url", length = 500)
    private String linkUrl;
}
