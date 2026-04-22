package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.EscalationRule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EscalationRuleRepository extends JpaRepository<EscalationRule, String> {}
