package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.CaseHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CaseHistoryRepository extends JpaRepository<CaseHistory, String> {
    List<CaseHistory> findByCaseIdOrderByActionOnAsc(String caseId);
}
