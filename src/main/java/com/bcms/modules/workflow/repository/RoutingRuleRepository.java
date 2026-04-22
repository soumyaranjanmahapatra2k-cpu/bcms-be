package com.bcms.modules.workflow.repository;

import com.bcms.modules.workflow.entity.RoutingRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoutingRuleRepository extends JpaRepository<RoutingRule, String> {
    List<RoutingRule> findByActiveFlagTrueOrderByPriorityOrderAsc();
}
