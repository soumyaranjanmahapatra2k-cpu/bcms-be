package com.bcms.modules.cases.entity;

import com.bcms.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

@Entity
@Table(name = "case_attachment", indexes = @Index(name = "idx_att_case", columnList = "case_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CaseAttachment extends BaseEntity {
    @Id @UuidGenerator
    @Column(name = "attachment_id", length = 36, updatable = false, nullable = false)
    private String attachmentId;

    @Column(name = "case_id", length = 36, nullable = false)
    private String caseId;

    @Column(name = "file_name", length = 255, nullable = false)
    private String fileName;

    @Column(name = "file_path", length = 500, nullable = false)
    private String filePath;

    @Column(name = "content_type", length = 120)
    private String contentType;

    @Column(name = "file_size")
    private long fileSize;
}
