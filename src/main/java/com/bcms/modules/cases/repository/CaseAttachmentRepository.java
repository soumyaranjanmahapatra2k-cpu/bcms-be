package com.bcms.modules.cases.repository;

import com.bcms.modules.cases.entity.CaseAttachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseAttachmentRepository extends JpaRepository<CaseAttachment, String> {
    List<CaseAttachment> findByCaseId(String caseId);
}
