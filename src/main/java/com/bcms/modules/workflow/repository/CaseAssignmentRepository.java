package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.CaseAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CaseAssignmentRepository extends JpaRepository<CaseAssignment, String> {
    List<CaseAssignment> findByCaseId(String caseId);
    List<CaseAssignment> findByCaseIdAndStepId(String caseId, String stepId);

    @Query("select a from CaseAssignment a where a.assignedUserId = :uid and a.status = 'PENDING'")
    List<CaseAssignment> findPendingForUser(@Param("uid") String userId);

    @Query("select a from CaseAssignment a where a.caseId = :caseId and a.stepId = :stepId and a.status = 'PENDING'")
    List<CaseAssignment> findPendingByStep(@Param("caseId") String caseId, @Param("stepId") String stepId);
}
