package com.bcms.modules.cases.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "case_comment", indexes = @Index(name = "idx_comment_case", columnList = "case_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseComment extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "comment_id", length = 36, updatable = false, nullable = false)
    private String commentId;

    @Column(name = "case_id", length = 36, nullable = false)
    private String caseId;

    @Column(name = "author_user_id", length = 36, nullable = false)
    private String authorUserId;

    @Column(name = "comment_text", columnDefinition = "TEXT", nullable = false)
    private String commentText;

    @Column(name = "comment_type", length = 30)
    private String commentType; // GENERAL, REVIEW, APPROVAL, CLARIFICATION
}
