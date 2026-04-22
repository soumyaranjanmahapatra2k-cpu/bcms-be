-- =========================================================================
-- BCMS Seed Master Data (V2)
-- Roles, statuses, departments, BUs, case types, categories, workflows,
-- workflow steps, routing rules, escalation rules.
-- All BCrypt-hashed passwords use the same value: Welcome@123
-- BCrypt: $2a$10$rPiEOcQdM8.PPSxv5lF/Ye4o7w8TbqfkLHcq5gBmNDrPlCJxq3RtO
-- =========================================================================

-- Roles
INSERT INTO role_master (role_id, role_name, role_description, active_flag, created_on, created_by) VALUES
('role-admin',      'ADMIN',      'System Administrator',          TRUE, CURRENT_TIMESTAMP, 'system'),
('role-submitter',  'SUBMITTER',  'Case originator / requestor',   TRUE, CURRENT_TIMESTAMP, 'system'),
('role-reviewer',   'REVIEWER',   'Reviews submitted cases',       TRUE, CURRENT_TIMESTAMP, 'system'),
('role-approver',   'APPROVER',   'Approves reviewed cases',       TRUE, CURRENT_TIMESTAMP, 'system'),
('role-management', 'MANAGEMENT', 'Final approver & escalations',  TRUE, CURRENT_TIMESTAMP, 'system'),
('role-auditor',    'AUDITOR',    'Read-only audit access',        TRUE, CURRENT_TIMESTAMP, 'system');

-- Status master (workflow states)
INSERT INTO status_master (status_code, display_name, description, is_terminal, active_flag, created_on, created_by) VALUES
('DRAFT',                  'Draft',                  'Case being authored',                     FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('UNDER_REVIEW',           'Under Review',           'Case is being reviewed',                  FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('PENDING_APPROVAL',       'Pending Approval',       'Awaiting approver decision',              FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('CLARIFICATION_REQUIRED', 'Clarification Required', 'Reviewer/Approver requested clarity',     FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('MORE_INFO_REQUIRED',     'More Info Required',     'Additional information requested',        FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('REWORK_REQUIRED',        'Rework Required',        'Case returned for substantive rework',    FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('APPROVED',               'Approved',               'Final approval granted',                  TRUE,  TRUE, CURRENT_TIMESTAMP, 'system'),
('REJECTED',               'Rejected',               'Case rejected',                           TRUE,  TRUE, CURRENT_TIMESTAMP, 'system');

-- Departments
INSERT INTO department_master (department_id, department_name, active_flag, created_on, created_by) VALUES
('dept-it',        'Information Technology', TRUE, CURRENT_TIMESTAMP, 'system'),
('dept-fin',       'Finance',                TRUE, CURRENT_TIMESTAMP, 'system'),
('dept-hr',        'Human Resources',        TRUE, CURRENT_TIMESTAMP, 'system'),
('dept-ops',       'Operations',             TRUE, CURRENT_TIMESTAMP, 'system'),
('dept-marketing', 'Marketing',              TRUE, CURRENT_TIMESTAMP, 'system');

-- Business units
INSERT INTO business_unit_master (business_unit_id, business_unit_name, active_flag, created_on, created_by) VALUES
('bu-corp',  'Corporate',     TRUE, CURRENT_TIMESTAMP, 'system'),
('bu-na',    'North America', TRUE, CURRENT_TIMESTAMP, 'system'),
('bu-emea',  'EMEA',          TRUE, CURRENT_TIMESTAMP, 'system'),
('bu-apac',  'APAC',          TRUE, CURRENT_TIMESTAMP, 'system');

-- Case types
INSERT INTO business_case_type (case_type_id, type_name, description, active_flag, created_on, created_by) VALUES
('ct-cap',  'Capital Investment',     'Capex requests above threshold', TRUE, CURRENT_TIMESTAMP, 'system'),
('ct-tech', 'Technology Initiative',  'IT projects, software, infra',   TRUE, CURRENT_TIMESTAMP, 'system'),
('ct-proc', 'Process Improvement',    'Operational improvements',       TRUE, CURRENT_TIMESTAMP, 'system'),
('ct-prod', 'New Product Proposal',   'New product / service ideas',    TRUE, CURRENT_TIMESTAMP, 'system');

-- Categories (with keywords used by AI rule-based classifier)
INSERT INTO idea_category (category_id, category_name, source_type, admin_override_flag, active_flag, keywords, created_on, created_by) VALUES
('cat-automation',    'Automation',           'Hybrid', FALSE, TRUE, 'automate,automation,rpa,bot,workflow,manual,repetitive', CURRENT_TIMESTAMP, 'system'),
('cat-cost-saving',   'Cost Saving',          'Hybrid', FALSE, TRUE, 'cost,saving,reduce,reduction,optimize,budget,expense',     CURRENT_TIMESTAMP, 'system'),
('cat-revenue',       'Revenue Growth',       'Hybrid', FALSE, TRUE, 'revenue,growth,sales,market,customer,acquisition',          CURRENT_TIMESTAMP, 'system'),
('cat-compliance',    'Compliance / Risk',    'Hybrid', FALSE, TRUE, 'compliance,regulation,gdpr,sox,risk,audit,policy',          CURRENT_TIMESTAMP, 'system'),
('cat-customer',      'Customer Experience',  'Hybrid', FALSE, TRUE, 'customer,experience,satisfaction,journey,nps',              CURRENT_TIMESTAMP, 'system'),
('cat-infra',         'Infrastructure',       'Hybrid', FALSE, TRUE, 'infrastructure,server,cloud,network,datacenter,aws,azure', CURRENT_TIMESTAMP, 'system'),
('cat-innovation',    'Innovation',           'Hybrid', FALSE, TRUE, 'innovation,ai,ml,data,analytics,machine learning',          CURRENT_TIMESTAMP, 'system');

-- Escalation rules
INSERT INTO escalation_rule (escalation_rule_id, rule_name, trigger_type, sla_hours, escalate_to_role, escalation_level, active_flag, created_on, created_by) VALUES
('esc-default-l1',  'Default L1 Escalation',  'SLA_BREACH', 48, 'MANAGEMENT', 1, TRUE, CURRENT_TIMESTAMP, 'system'),
('esc-high-cost',   'High-Cost Escalation',   'PRIORITY_RULE', 24, 'MANAGEMENT', 2, TRUE, CURRENT_TIMESTAMP, 'system');

-- Workflow definitions
INSERT INTO workflow_definition (workflow_id, workflow_name, case_type_id, version, active_flag, created_on, created_by) VALUES
('wf-standard',       'Standard 2-Step Workflow',          'ct-tech',  1, TRUE, CURRENT_TIMESTAMP, 'system'),
('wf-capex',          'Capex Approval Workflow',           'ct-cap',   1, TRUE, CURRENT_TIMESTAMP, 'system'),
('wf-process',        'Process Improvement Workflow',      'ct-proc',  1, TRUE, CURRENT_TIMESTAMP, 'system'),
('wf-product',        'New Product Workflow (parallel)',   'ct-prod',  1, TRUE, CURRENT_TIMESTAMP, 'system'),
('wf-high-value',     'High-Value Capex (3 levels)',       'ct-cap',   2, TRUE, CURRENT_TIMESTAMP, 'system');

-- Steps
-- wf-standard: Reviewer -> Approver
INSERT INTO workflow_step (step_id, workflow_id, step_name, sequence_no, approval_type, is_parallel, parallel_strategy, parallel_group_code, approver_role, sla_hours, escalation_rule_id, allowed_actions, created_on, created_by) VALUES
('step-std-1', 'wf-standard', 'Initial Review',  1, 'Review',        FALSE, NULL, NULL, 'REVIEWER', 48, 'esc-default-l1', 'FORWARD,REWORK,CLARIFICATION,MORE_INFO,REJECT', CURRENT_TIMESTAMP, 'system'),
('step-std-2', 'wf-standard', 'Final Approval',  2, 'FinalApproval', FALSE, NULL, NULL, 'APPROVER', 72, 'esc-default-l1', 'APPROVE,REJECT,REWORK,CLARIFICATION',           CURRENT_TIMESTAMP, 'system');

-- wf-capex: Reviewer -> Approver -> Management
INSERT INTO workflow_step (step_id, workflow_id, step_name, sequence_no, approval_type, is_parallel, parallel_strategy, parallel_group_code, approver_role, sla_hours, escalation_rule_id, allowed_actions, created_on, created_by) VALUES
('step-cap-1', 'wf-capex', 'Reviewer Check',     1, 'Review',        FALSE, NULL, NULL, 'REVIEWER',   48, 'esc-default-l1', 'FORWARD,REWORK,CLARIFICATION,MORE_INFO,REJECT', CURRENT_TIMESTAMP, 'system'),
('step-cap-2', 'wf-capex', 'Approver Decision',  2, 'Approval',      FALSE, NULL, NULL, 'APPROVER',   48, 'esc-default-l1', 'APPROVE,REJECT,REWORK,CLARIFICATION',           CURRENT_TIMESTAMP, 'system'),
('step-cap-3', 'wf-capex', 'Management Sign-off',3, 'FinalApproval', FALSE, NULL, NULL, 'MANAGEMENT', 72, 'esc-default-l1', 'APPROVE,REJECT',                                CURRENT_TIMESTAMP, 'system');

-- wf-process: single review then approval
INSERT INTO workflow_step (step_id, workflow_id, step_name, sequence_no, approval_type, is_parallel, parallel_strategy, parallel_group_code, approver_role, sla_hours, escalation_rule_id, allowed_actions, created_on, created_by) VALUES
('step-pr-1', 'wf-process', 'Review',           1, 'Review',        FALSE, NULL, NULL, 'REVIEWER', 48, 'esc-default-l1', 'FORWARD,REWORK,REJECT', CURRENT_TIMESTAMP, 'system'),
('step-pr-2', 'wf-process', 'Approval',         2, 'FinalApproval', FALSE, NULL, NULL, 'APPROVER', 48, 'esc-default-l1', 'APPROVE,REJECT,REWORK', CURRENT_TIMESTAMP, 'system');

-- wf-product: parallel reviewers (ANY) then approval
INSERT INTO workflow_step (step_id, workflow_id, step_name, sequence_no, approval_type, is_parallel, parallel_strategy, parallel_group_code, approver_role, sla_hours, escalation_rule_id, allowed_actions, created_on, created_by) VALUES
('step-prod-1', 'wf-product', 'Parallel Review (ANY)', 1, 'Review',        TRUE,  'ANY', 'review-grp', 'REVIEWER', 48, 'esc-default-l1', 'FORWARD,REWORK,REJECT', CURRENT_TIMESTAMP, 'system'),
('step-prod-2', 'wf-product', 'Final Approval',        2, 'FinalApproval', FALSE, NULL,  NULL,         'APPROVER', 72, 'esc-default-l1', 'APPROVE,REJECT,REWORK', CURRENT_TIMESTAMP, 'system');

-- wf-high-value: Reviewer -> Parallel Approvers (ALL) -> Management
INSERT INTO workflow_step (step_id, workflow_id, step_name, sequence_no, approval_type, is_parallel, parallel_strategy, parallel_group_code, approver_role, sla_hours, escalation_rule_id, allowed_actions, created_on, created_by) VALUES
('step-hv-1', 'wf-high-value', 'Reviewer',                   1, 'Review',        FALSE, NULL,  NULL,        'REVIEWER',   48, 'esc-default-l1', 'FORWARD,REWORK,REJECT', CURRENT_TIMESTAMP, 'system'),
('step-hv-2', 'wf-high-value', 'Joint Approval (ALL)',       2, 'Approval',      TRUE,  'ALL', 'jt-appr',   'APPROVER',   24, 'esc-high-cost',  'APPROVE,REJECT',        CURRENT_TIMESTAMP, 'system'),
('step-hv-3', 'wf-high-value', 'Executive Sign-off',         3, 'FinalApproval', FALSE, NULL,  NULL,        'MANAGEMENT', 24, 'esc-high-cost',  'APPROVE,REJECT',        CURRENT_TIMESTAMP, 'system');

-- Routing rules: pick wf-high-value when capex cost >= 100,000; otherwise wf-capex.
INSERT INTO routing_rule (routing_rule_id, rule_name, rule_description, workflow_id, case_type_id, category_id, department_id, business_unit_id, cost_from, cost_to, priority_order, active_flag, created_on, created_by) VALUES
('rr-capex-high', 'High-Value Capex >= 100k',  'Routes Capex above 100,000 through 3-level approval', 'wf-high-value', 'ct-cap',  NULL, NULL, NULL, 100000.00, NULL,       10,  TRUE, CURRENT_TIMESTAMP, 'system'),
('rr-capex-low',  'Standard Capex < 100k',     'Standard Capex routing',                              'wf-capex',      'ct-cap',  NULL, NULL, NULL, NULL,      99999.99,   20,  TRUE, CURRENT_TIMESTAMP, 'system'),
('rr-tech',       'Technology default',        'Tech initiatives default to standard workflow',       'wf-standard',   'ct-tech', NULL, NULL, NULL, NULL,      NULL,       50,  TRUE, CURRENT_TIMESTAMP, 'system'),
('rr-process',    'Process default',           'Process improvement default workflow',                'wf-process',    'ct-proc', NULL, NULL, NULL, NULL,      NULL,       50,  TRUE, CURRENT_TIMESTAMP, 'system'),
('rr-product',    'Product parallel review',   'New product proposals use parallel review',           'wf-product',    'ct-prod', NULL, NULL, NULL, NULL,      NULL,       50,  TRUE, CURRENT_TIMESTAMP, 'system');
