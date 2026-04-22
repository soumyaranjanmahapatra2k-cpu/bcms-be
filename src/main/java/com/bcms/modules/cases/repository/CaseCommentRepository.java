package com.bcms.modules.cases.repository;

import com.bcms.modules.cases.entity.CaseComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseCommentRepository extends JpaRepository<CaseComment, String> {
    List<CaseComment> findByCaseIdOrderByCreatedOnAsc(String caseId);
}
