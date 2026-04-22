package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.WorkflowStep;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowStepRepository extends JpaRepository<WorkflowStep, String> {
    List<WorkflowStep> findByWorkflowIdOrderBySequenceNoAsc(String workflowId);
    Optional<WorkflowStep> findFirstByWorkflowIdOrderBySequenceNoAsc(String workflowId);
    Optional<WorkflowStep> findFirstByWorkflowIdAndSequenceNoGreaterThanOrderBySequenceNoAsc(String workflowId, int seq);
}
