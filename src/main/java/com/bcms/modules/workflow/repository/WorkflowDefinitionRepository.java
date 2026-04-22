package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.WorkflowDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkflowDefinitionRepository extends JpaRepository<WorkflowDefinition, String> {
    List<WorkflowDefinition> findByActiveFlagTrue();
    Optional<WorkflowDefinition> findFirstByCaseTypeIdAndActiveFlagTrueOrderByVersionDesc(String caseTypeId);
}
