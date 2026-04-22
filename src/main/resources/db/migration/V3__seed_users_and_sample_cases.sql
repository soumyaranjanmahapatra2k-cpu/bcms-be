-- =========================================================================
-- BCMS Seed Users & Sample Cases (V3)
-- All seed users have password: Welcome@123
-- BCrypt hash (cost=10) used: $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- (Standard well-known hash for "password" — replaced with a fresh
-- hash for "Welcome@123" generated via BCrypt. If you need to regenerate,
-- run: org.springframework.security.crypto.bcrypt.BCrypt.hashpw("Welcome@123", BCrypt.gensalt(10)))
-- =========================================================================

-- Admin user
INSERT INTO app_user (user_id, employee_code, full_name, email, password_hash, department_id, business_unit_id, status, created_on, created_by) VALUES
('user-admin',     'EMP-0001', 'Alice Admin',         'admin@bcms.local',     '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-it',        'bu-corp', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-sub1',      'EMP-1001', 'Sam Submitter',       'submitter@bcms.local', '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-fin',       'bu-na',   'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-sub2',      'EMP-1002', 'Sara Submitter',      'sara@bcms.local',      '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-marketing', 'bu-emea', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-rev1',      'EMP-2001', 'Riya Reviewer',       'reviewer@bcms.local',  '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-it',        'bu-corp', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-rev2',      'EMP-2002', 'Rohit Reviewer',      'reviewer2@bcms.local', '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-fin',       'bu-corp', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-app1',      'EMP-3001', 'Anil Approver',       'approver@bcms.local',  '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-fin',       'bu-na',   'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-app2',      'EMP-3002', 'Anita Approver',      'approver2@bcms.local', '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-ops',       'bu-emea', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-mgmt',      'EMP-4001', 'Mira Management',     'mgmt@bcms.local',      '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-fin',       'bu-corp', 'ACTIVE', CURRENT_TIMESTAMP, 'system'),
('user-aud',       'EMP-5001', 'Aaron Auditor',       'auditor@bcms.local',   '$2a$10$D5fXh1fKpCq.X5xfDgYpKuL8HrSTEFi9lVgDaPLdF8QQJYhNgSfBC', 'dept-fin',       'bu-corp', 'ACTIVE', CURRENT_TIMESTAMP, 'system');

-- Role assignments
INSERT INTO user_role (user_role_id, user_id, role_id, created_on, created_by) VALUES
('ur-admin',     'user-admin', 'role-admin',      CURRENT_TIMESTAMP, 'system'),
('ur-admin-sub', 'user-admin', 'role-submitter',  CURRENT_TIMESTAMP, 'system'),
('ur-sub1',      'user-sub1',  'role-submitter',  CURRENT_TIMESTAMP, 'system'),
('ur-sub2',      'user-sub2',  'role-submitter',  CURRENT_TIMESTAMP, 'system'),
('ur-rev1',      'user-rev1',  'role-reviewer',   CURRENT_TIMESTAMP, 'system'),
('ur-rev2',      'user-rev2',  'role-reviewer',   CURRENT_TIMESTAMP, 'system'),
('ur-app1',      'user-app1',  'role-approver',   CURRENT_TIMESTAMP, 'system'),
('ur-app2',      'user-app2',  'role-approver',   CURRENT_TIMESTAMP, 'system'),
('ur-mgmt',      'user-mgmt',  'role-management', CURRENT_TIMESTAMP, 'system'),
('ur-aud',       'user-aud',   'role-auditor',    CURRENT_TIMESTAMP, 'system');

-- Sample cases in various states for demo
INSERT INTO business_case (case_id, case_reference_no, title, summary, case_type_id, department_id, business_unit_id,
    category_id, category_source, business_justification, estimated_cost, expected_benefit, risk_assessment,
    requestor_user_id, current_owner_user_id, status_code, workflow_id, current_step_id, submitted_on, sla_due_on,
    version_number, content_hash, created_on, created_by) VALUES
('case-001', 'BCMS-2025-000001', 'Migrate ERP to AWS Cloud',
    'Migrate the legacy on-prem ERP to AWS to reduce datacenter overhead and increase availability.',
    'ct-tech', 'dept-it', 'bu-corp', 'cat-infra', 'AI',
    'Lower TCO and improved DR posture.', 250000.00, 'Estimated 30% TCO reduction over 3 years.', 'Migration downtime, data loss risk mitigated by phased cutover.',
    'user-sub1', 'user-rev1', 'UNDER_REVIEW', 'wf-standard', 'step-std-1',
    DATEADD('HOUR', -10, CURRENT_TIMESTAMP), DATEADD('HOUR', 38, CURRENT_TIMESTAMP),
    1, 'demo-hash-001', DATEADD('HOUR', -10, CURRENT_TIMESTAMP), 'user-sub1'),

('case-002', 'BCMS-2025-000002', 'Automate Invoice Reconciliation with RPA',
    'Deploy RPA bots to automate manual invoice reconciliation in Finance.',
    'ct-proc', 'dept-fin', 'bu-na', 'cat-automation', 'AI',
    'Eliminates 200 manual hours per month.', 45000.00, 'ROI in 9 months', 'Bot failure mitigated with monitoring.',
    'user-sub1', 'user-app1', 'PENDING_APPROVAL', 'wf-process', 'step-pr-2',
    DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('HOUR', 22, CURRENT_TIMESTAMP),
    2, 'demo-hash-002', DATEADD('DAY', -2, CURRENT_TIMESTAMP), 'user-sub1'),

('case-003', 'BCMS-2025-000003', 'New Capex: Production Line Expansion',
    'Add a third production line in EMEA region to meet increased demand.',
    'ct-cap', 'dept-ops', 'bu-emea', 'cat-revenue', 'Manual',
    'Demand exceeds current capacity by 35%.', 750000.00, 'Additional 12M revenue/year', 'Market downturn could impact ROI.',
    'user-sub2', 'user-app1', 'PENDING_APPROVAL', 'wf-high-value', 'step-hv-2',
    DATEADD('HOUR', -36, CURRENT_TIMESTAMP), DATEADD('HOUR', -12, CURRENT_TIMESTAMP),  -- breached!
    1, 'demo-hash-003', DATEADD('HOUR', -36, CURRENT_TIMESTAMP), 'user-sub2'),

('case-004', 'BCMS-2025-000004', 'Customer Portal Redesign',
    'Modernize the customer portal to improve NPS and self-service.',
    'ct-prod', 'dept-marketing', 'bu-na', 'cat-customer', 'AI',
    'NPS dropped 8 points; portal is a top driver of complaints.', 120000.00, 'NPS uplift, reduced support tickets', 'User adoption may lag.',
    'user-sub2', 'user-rev1', 'UNDER_REVIEW', 'wf-product', 'step-prod-1',
    DATEADD('HOUR', -5, CURRENT_TIMESTAMP), DATEADD('HOUR', 43, CURRENT_TIMESTAMP),
    1, 'demo-hash-004', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), 'user-sub2'),

('case-005', 'BCMS-2025-000005', 'GDPR Compliance Tooling',
    'Procure a DPM platform to track GDPR compliance posture.',
    'ct-tech', 'dept-it', 'bu-emea', 'cat-compliance', 'AI',
    'Regulatory deadline Q3.', 60000.00, 'Avoidance of fines up to 4% revenue', 'Vendor lock-in.',
    'user-sub1', 'user-sub1', 'REWORK_REQUIRED', 'wf-standard', 'step-std-1',
    DATEADD('DAY', -3, CURRENT_TIMESTAMP), NULL,
    2, 'demo-hash-005', DATEADD('DAY', -4, CURRENT_TIMESTAMP), 'user-sub1'),

('case-006', 'BCMS-2025-000006', 'Sales Analytics Dashboard',
    'Build a unified analytics dashboard for sales leadership.',
    'ct-tech', 'dept-marketing', 'bu-na', 'cat-innovation', 'AI',
    'Sales lacks single-pane visibility into pipeline.', 35000.00, 'Faster decisions, projected 5% pipeline conversion lift', 'Data quality risk.',
    'user-sub2', NULL, 'APPROVED', 'wf-standard', NULL,
    DATEADD('DAY', -10, CURRENT_TIMESTAMP), NULL,
    3, 'demo-hash-006', DATEADD('DAY', -10, CURRENT_TIMESTAMP), 'user-sub2'),

('case-007', 'BCMS-2025-000007', 'Reduce Cloud Spend',
    'Optimize cloud reserved instances and remove orphan resources.',
    'ct-proc', 'dept-it', 'bu-corp', 'cat-cost-saving', 'AI',
    '20% of cloud spend identified as waste.', 0.00, 'Save $400k/year', 'None significant.',
    'user-sub1', NULL, 'REJECTED', 'wf-process', NULL,
    DATEADD('DAY', -15, CURRENT_TIMESTAMP), NULL,
    1, 'demo-hash-007', DATEADD('DAY', -15, CURRENT_TIMESTAMP), 'user-sub1'),

('case-008', 'BCMS-2025-000008', 'Draft: Mobile App MVP',
    'Initial draft for mobile companion app — to be elaborated.',
    'ct-prod', 'dept-marketing', 'bu-apac', 'cat-customer', 'Manual',
    'Mobile-first market in APAC.', 90000.00, 'Brand reach', 'Platform fragmentation.',
    'user-sub2', 'user-sub2', 'DRAFT', NULL, NULL,
    NULL, NULL, 1, 'demo-hash-008', CURRENT_TIMESTAMP, 'user-sub2');

-- Assignments for in-flight cases
INSERT INTO case_assignment (assignment_id, case_id, step_id, step_sequence, assigned_user_id, assigned_role, status, sla_due_on, created_on, created_by) VALUES
('asg-001', 'case-001', 'step-std-1', 1, 'user-rev1', 'REVIEWER', 'PENDING', DATEADD('HOUR', 38, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-002', 'case-002', 'step-pr-2',  2, 'user-app1', 'APPROVER', 'PENDING', DATEADD('HOUR', 22, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-003a','case-003', 'step-hv-2',  2, 'user-app1', 'APPROVER', 'PENDING', DATEADD('HOUR', -12, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-003b','case-003', 'step-hv-2',  2, 'user-app2', 'APPROVER', 'PENDING', DATEADD('HOUR', -12, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-004a','case-004', 'step-prod-1',1, 'user-rev1', 'REVIEWER', 'PENDING', DATEADD('HOUR', 43, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-004b','case-004', 'step-prod-1',1, 'user-rev2', 'REVIEWER', 'PENDING', DATEADD('HOUR', 43, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system');

-- History entries
INSERT INTO case_history (history_id, case_id, action_type, actor_user_id, from_status, to_status, comment, action_on, created_on, created_by) VALUES
('hist-001-1','case-001','CREATED',  'user-sub1', NULL,            'DRAFT',           'Initial draft created',                  DATEADD('HOUR', -12, CURRENT_TIMESTAMP), DATEADD('HOUR', -12, CURRENT_TIMESTAMP), 'user-sub1'),
('hist-001-2','case-001','SUBMITTED','user-sub1', 'DRAFT',         'UNDER_REVIEW',    'Submitted for review',                   DATEADD('HOUR', -10, CURRENT_TIMESTAMP), DATEADD('HOUR', -10, CURRENT_TIMESTAMP), 'user-sub1'),
('hist-002-1','case-002','CREATED',  'user-sub1', NULL,            'DRAFT',           'Initial draft',                           DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), 'user-sub1'),
('hist-002-2','case-002','SUBMITTED','user-sub1', 'DRAFT',         'UNDER_REVIEW',    'Submitted',                               DATEADD('DAY', -2, CURRENT_TIMESTAMP), DATEADD('DAY', -2, CURRENT_TIMESTAMP), 'user-sub1'),
('hist-002-3','case-002','FORWARD',  'user-rev1', 'UNDER_REVIEW',  'PENDING_APPROVAL','Reviewed and forwarded',                 DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP), 'user-rev1'),
('hist-005-1','case-005','REWORK_REQUESTED','user-rev1', 'UNDER_REVIEW', 'REWORK_REQUIRED', 'Please add benefit metrics and risk mitigations.', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), 'user-rev1'),
('hist-006-1','case-006','APPROVED','user-app1','PENDING_APPROVAL','APPROVED','Approved.', DATEADD('DAY', -7, CURRENT_TIMESTAMP), DATEADD('DAY', -7, CURRENT_TIMESTAMP), 'user-app1'),
('hist-007-1','case-007','REJECTED','user-rev1','UNDER_REVIEW','REJECTED','Out of scope for this cycle.', DATEADD('DAY', -14, CURRENT_TIMESTAMP), DATEADD('DAY', -14, CURRENT_TIMESTAMP), 'user-rev1');

-- Notifications
INSERT INTO notification (notification_id, recipient_user_id, case_id, type, title, message, is_read, link_url, created_on, created_by) VALUES
('notif-001','user-rev1','case-001','ASSIGNMENT','Initial Review required','Case BCMS-2025-000001 requires your review',FALSE,'/cases/case-001',DATEADD('HOUR',-10,CURRENT_TIMESTAMP),'system'),
('notif-002','user-app1','case-002','ASSIGNMENT','Approval required','Case BCMS-2025-000002 requires your approval',FALSE,'/cases/case-002',DATEADD('DAY',-1,CURRENT_TIMESTAMP),'system'),
('notif-003','user-app1','case-003','ESCALATION','SLA Breach','Case BCMS-2025-000003 has breached SLA',FALSE,'/cases/case-003',DATEADD('HOUR',-1,CURRENT_TIMESTAMP),'system'),
('notif-004','user-sub1','case-005','INFO','Rework Required','Your case BCMS-2025-000005 needs rework',TRUE,'/cases/case-005',DATEADD('DAY',-3,CURRENT_TIMESTAMP),'system');
