-- =========================================================================
-- BCMS V5: Comprehensive Sample Ideas / Cases across all workflow stages
-- Covers: DRAFT, UNDER_REVIEW, PENDING_APPROVAL, CLARIFICATION_REQUIRED,
--         MORE_INFO_REQUIRED, REWORK_REQUIRED, ESCALATED, APPROVED,
--         REJECTED, CANCELLED  (20 realistic business cases)
-- =========================================================================

-- Additional status codes used by the engine but missing from V2 seed
INSERT INTO status_master (status_code, display_name, description, is_terminal, active_flag, created_on, created_by) VALUES
('ESCALATED',  'Escalated',  'Case escalated to higher authority',       FALSE, TRUE, CURRENT_TIMESTAMP, 'system'),
('CANCELLED',  'Cancelled',  'Case withdrawn / cancelled by requestor',  TRUE,  TRUE, CURRENT_TIMESTAMP, 'system'),
('CLOSED',     'Closed',     'Case fully closed after approval',         TRUE,  TRUE, CURRENT_TIMESTAMP, 'system');

-- =========================================================================
-- DRAFT CASES (2)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-101', 'BCMS-2026-000101',
  'AI-Powered Real-Time Fraud Detection',
  'Implement an ML-based transaction fraud scoring system integrated with the payment gateway to flag anomalies in real time and reduce chargeback losses.',
  'ct-tech', 'dept-fin', 'bu-corp', 'cat-innovation', 'AI', 91,
  'Chargebacks cost $3.2M last fiscal year; industry benchmarks show ML reduces false positives by 40% vs rule-based systems.',
  180000.00, 'Estimated $2.4M annual chargeback reduction + 0.3% improvement in authorisation rate.',
  'Model drift if not retrained quarterly; requires PCI-DSS scope review.',
  'user-sub1', 'user-sub1', 'DRAFT',
  NULL, NULL, NULL, NULL, NULL,
  1, 'hash-101', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
),
(
  'case-102', 'BCMS-2026-000102',
  'Singapore Regional Hub — Leasehold Fitout',
  'Secure and fit out a 15,000 sqft leasehold office in Singapore to serve as the APAC regional HQ replacing three smaller satellite offices.',
  'ct-cap', 'dept-ops', 'bu-apac', 'cat-revenue', 'Manual', NULL,
  'Three current APAC offices account for 42% higher per-seat cost than a consolidated hub. Travel costs between sites are $600k/year.',
  2100000.00, 'Per-seat cost down 28%; enables 30% headcount growth without additional real estate spend.',
  'Currency fluctuation (SGD/USD); construction delays common in that market.',
  'user-sub2', 'user-sub2', 'DRAFT',
  NULL, NULL, NULL, NULL, NULL,
  1, 'hash-102', DATEADD('DAY', -1, CURRENT_TIMESTAMP), 'user-sub2',
  'LOW', 0, 0
);

-- =========================================================================
-- UNDER_REVIEW CASES (3)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-103', 'BCMS-2026-000103',
  'Automated Vendor Invoice Processing with OCR + AI',
  'Replace manual invoice matching in Accounts Payable with an OCR-driven intelligent extraction platform connected to ERP, reducing cycle time from 12 days to 2.',
  'ct-proc', 'dept-fin', 'bu-na', 'cat-automation', 'AI', 88,
  'AP team processes 14,000 invoices/month with 6.2% error rate; late-payment penalties totalled $420k last year.',
  52000.00, 'Save 1,800 manual hours/month; eliminate late-payment penalties; error rate target < 0.5%.',
  'Vendor integration complexity; requires legal sign-off on e-signature standards.',
  'user-sub1', 'user-rev2', 'UNDER_REVIEW',
  'wf-process', 'step-pr-1',
  DATEADD('HOUR', -18, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 30, CURRENT_TIMESTAMP),
  1, 'hash-103', DATEADD('HOUR', -20, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
),
(
  'case-104', 'BCMS-2026-000104',
  'Zero-Trust Network Architecture Roll-out',
  'Decommission legacy flat VPN model and migrate all 3,800 users to a Zero-Trust Network Access (ZTNA) framework with identity-aware proxies and continuous device posture checks.',
  'ct-tech', 'dept-it', 'bu-corp', 'cat-compliance', 'AI', 79,
  'Three ransomware incidents in 18 months cost $1.1M in remediation; cyber insurance premiums rose 35%. Zero-Trust is now a board-level mandate.',
  310000.00, 'Reduce lateral-movement attack surface by >90%; satisfy cyber insurance policy requirements; avoid estimated $2M incident cost.',
  'User disruption during cutover; requires MFA rollout as prerequisite.',
  'user-sub1', 'user-rev1', 'UNDER_REVIEW',
  'wf-standard', 'step-std-1',
  DATEADD('HOUR', -6, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 42, CURRENT_TIMESTAMP),
  1, 'hash-104', DATEADD('HOUR', -8, CURRENT_TIMESTAMP), 'user-sub1',
  'HIGH', 0, 0
),
(
  'case-105', 'BCMS-2026-000105',
  'Digital HR Self-Service & Onboarding Portal',
  'Build an employee self-service portal covering onboarding checklists, leave management, payslips, and performance goal-setting — replacing 4 disconnected internal tools.',
  'ct-prod', 'dept-hr', 'bu-emea', 'cat-customer', 'AI', 74,
  'New-hire satisfaction score is 58/100 due to fragmented onboarding; HR spends 3 hours per new hire on manual form processing.',
  95000.00, 'Onboarding NPS target > 80; save 2,200 HR hours/year; 15% reduction in 90-day attrition.',
  'Change management; single-sign-on integration across 4 legacy systems.',
  'user-sub2', 'user-rev1', 'UNDER_REVIEW',
  'wf-product', 'step-prod-1',
  DATEADD('HOUR', -14, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 34, CURRENT_TIMESTAMP),
  1, 'hash-105', DATEADD('HOUR', -16, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 0
);

-- =========================================================================
-- PENDING_APPROVAL CASES (3)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-106', 'BCMS-2026-000106',
  'Enterprise Data Lake Modernisation — AWS S3 + Glue',
  'Migrate fragmented departmental data marts to a centralised AWS Data Lake using S3, Glue ETL, and Athena, enabling cross-domain analytics and ML workloads.',
  'ct-tech', 'dept-it', 'bu-corp', 'cat-innovation', 'AI', 86,
  'Current state has 11 siloed data sources; analytics teams spend 70% of time on data prep. Projected 3× increase in ML model deployment velocity.',
  420000.00, 'Reduce data-prep effort by 60%; enable $1.5M incremental analytics-driven revenue; platform for AI roadmap.',
  'Data governance gaps; PII migration requires DPO sign-off; AWS cost overrun risk.',
  'user-sub1', 'user-app1', 'PENDING_APPROVAL',
  'wf-standard', 'step-std-2',
  DATEADD('DAY', -4, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 20, CURRENT_TIMESTAMP),
  2, 'hash-106', DATEADD('DAY', -5, CURRENT_TIMESTAMP), 'user-sub1',
  'HIGH', 0, 0
),
(
  'case-107', 'BCMS-2026-000107',
  'New Market Entry — Southeast Asia Expansion',
  'Establish a commercial presence in Indonesia and Vietnam through a joint-venture model, targeting $8M GMV in Year 1. Includes regulatory registration, hiring, and go-to-market funding.',
  'ct-cap', 'dept-marketing', 'bu-apac', 'cat-revenue', 'Manual', NULL,
  'APAC GMV grew 62% YoY; SEA represents the largest untapped segment per market analysis. Competitor entered Indonesia Q4 last year.',
  650000.00, '$8M GMV Year 1; $25M GMV Year 3. First-mover advantage in Vietnam.',
  'Regulatory timeline uncertainty; currency risk; partner due-diligence required.',
  'user-sub2', 'user-app2', 'PENDING_APPROVAL',
  'wf-capex', 'step-cap-2',
  DATEADD('DAY', -3, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 45, CURRENT_TIMESTAMP),
  2, 'hash-107', DATEADD('DAY', -6, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 0
),
(
  'case-108', 'BCMS-2026-000108',
  'Fleet Electrification Programme — 80 Vehicles',
  'Replace 80 diesel fleet vehicles with BEV equivalents over 24 months aligned with net-zero 2030 commitment. Includes charging infrastructure at 6 depots.',
  'ct-proc', 'dept-ops', 'bu-emea', 'cat-cost-saving', 'AI', 81,
  'Diesel fleet emits 3,400 tCO2e/year; EU carbon pricing adds ~$280k/year from 2026. EV TCO lower by 22% over 5 years.',
  1400000.00, 'Carbon cost avoidance $1.4M over 5 years; 22% reduction in fleet TCO; ESG reporting milestone.',
  'Charging infrastructure lead times 6-9 months; grid capacity at 2 depots needs upgrade.',
  'user-sub1', 'user-app1', 'PENDING_APPROVAL',
  'wf-process', 'step-pr-2',
  DATEADD('DAY', -1, CURRENT_TIMESTAMP), NULL, DATEADD('HOUR', 5, CURRENT_TIMESTAMP),  -- AT_RISK: only 5h left
  2, 'hash-108', DATEADD('DAY', -4, CURRENT_TIMESTAMP), 'user-sub1',
  'HIGH', 0, 0
);

-- =========================================================================
-- CLARIFICATION_REQUIRED (1)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-109', 'BCMS-2026-000109',
  'Blockchain-Based Supply Chain Traceability',
  'Deploy a permissioned blockchain (Hyperledger Fabric) to track raw-material provenance from tier-3 suppliers through to final assembly — reducing audit time and enabling real-time ESG reporting.',
  'ct-tech', 'dept-ops', 'bu-corp', 'cat-compliance', 'AI', 68,
  'Regulatory traceability requirements tighten in 2027; manual audit process costs $320k/year. Major retail clients requesting provenance certification.',
  275000.00, 'Audit cost reduction $280k/year; unlock $15M in regulated-retail contracts; reduce supplier dispute resolution from 22 to 3 days.',
  'Network onboarding requires supplier buy-in; smart contract bugs; key management complexity.',
  'user-sub2', 'user-sub2', 'CLARIFICATION_REQUIRED',
  'wf-standard', 'step-std-1',
  DATEADD('DAY', -5, CURRENT_TIMESTAMP), NULL, NULL,
  1, 'hash-109', DATEADD('DAY', -7, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 0
);

-- =========================================================================
-- MORE_INFO_REQUIRED (1)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-110', 'BCMS-2026-000110',
  'Customer Loyalty & Rewards Platform',
  'Launch a points-based loyalty programme for B2C customers with tiered rewards, gamification mechanics, and a white-label mobile wallet integration.',
  'ct-prod', 'dept-marketing', 'bu-na', 'cat-customer', 'AI', 77,
  'Repeat-purchase rate is 34% vs industry average of 52%; loyalty programme is identified as top lever in customer research.',
  210000.00, 'Increase repeat-purchase rate to 48% in 18 months; +$6.2M incremental revenue; NPS improvement of 12 points.',
  'Programme economics need actuarial modelling; fraud/abuse on points system; mobile platform fragmentation.',
  'user-sub1', 'user-sub1', 'MORE_INFO_REQUIRED',
  'wf-product', 'step-prod-1',
  DATEADD('DAY', -8, CURRENT_TIMESTAMP), NULL, NULL,
  1, 'hash-110', DATEADD('DAY', -10, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
);

-- =========================================================================
-- REWORK_REQUIRED (2)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-111', 'BCMS-2026-000111',
  'Managed Service Provider Vendor Consolidation',
  'Consolidate IT support from 6 regional MSPs to a single global MSP partner, standardising SLAs and reducing management overhead.',
  'ct-proc', 'dept-it', 'bu-corp', 'cat-cost-saving', 'AI', 72,
  'Current 6-vendor model costs $1.8M/year with inconsistent SLAs. Single-vendor RFP shortlist shows $520k/year saving.',
  30000.00, '$520k/year operational saving; single point of accountability; 30% ticket resolution improvement.',
  'Vendor concentration risk; transition period service disruption.',
  'user-sub1', 'user-sub1', 'REWORK_REQUIRED',
  'wf-process', 'step-pr-1',
  DATEADD('DAY', -6, CURRENT_TIMESTAMP), NULL, NULL,
  2, 'hash-111', DATEADD('DAY', -9, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 1
),
(
  'case-112', 'BCMS-2026-000112',
  'Legacy COBOL Payroll — Java Spring Boot Migration',
  'Rewrite 48-year-old COBOL payroll system to a modern Java Spring Boot microservice with cloud-native deployment, eliminating dependency on mainframe specialists.',
  'ct-tech', 'dept-it', 'bu-corp', 'cat-automation', 'AI', 65,
  'Only 2 COBOL contractors support the system; both retire within 18 months. Mainframe licence costs $380k/year. System cannot support mobile payslips.',
  890000.00, 'Eliminate $380k mainframe licence; reduce payroll run time from 8h to 45min; enable self-service payslip app.',
  'Business continuity during parallel run; COBOL-to-Java logic parity risk; payroll accuracy is zero-tolerance.',
  'user-sub2', 'user-sub2', 'REWORK_REQUIRED',
  'wf-standard', 'step-std-1',
  DATEADD('DAY', -12, CURRENT_TIMESTAMP), NULL, NULL,
  3, 'hash-112', DATEADD('DAY', -20, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 2
);

-- =========================================================================
-- ESCALATED (2)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count, last_escalated_on)
VALUES
(
  'case-113', 'BCMS-2026-000113',
  'Global Payroll Platform Upgrade — Workday HCM',
  'Migrate payroll across 12 countries from disparate local tools to Workday HCM to deliver unified payroll compliance, real-time reporting, and employee experience improvements.',
  'ct-tech', 'dept-fin', 'bu-corp', 'cat-automation', 'AI', 83,
  'Non-compliance risk in 3 EU jurisdictions due to outdated tax tables; manual consolidation costs Finance 40 days/year per reporting cycle.',
  480000.00, 'Compliance risk elimination; 40 analyst-days saved annually; single source of truth for workforce data.',
  'Multi-country data migration complexity; cutover timing must avoid payroll cycle dates.',
  'user-sub1', 'user-mgmt', 'ESCALATED',
  'wf-standard', 'step-std-2',
  DATEADD('DAY', -6, CURRENT_TIMESTAMP), NULL, DATEADD('DAY', -1, CURRENT_TIMESTAMP),  -- breached 1 day ago
  2, 'hash-113', DATEADD('DAY', -8, CURRENT_TIMESTAMP), 'user-sub1',
  'HIGH', 1, 0, DATEADD('HOUR', -2, CURRENT_TIMESTAMP)
),
(
  'case-114', 'BCMS-2026-000114',
  'APAC Tier-3 Data Centre Construction — Jakarta',
  'Build a Tier-3 co-location data centre in Jakarta to reduce APAC cloud egress costs, meet Indonesian data-residency requirements, and improve sub-100ms latency for APAC users.',
  'ct-cap', 'dept-it', 'bu-apac', 'cat-infra', 'Manual', NULL,
  'Indonesian data-residency law effective Jan 2027 mandates local storage of citizen data. Cloud egress costs $1.2M/year. APAC P99 latency at 340ms vs 80ms target.',
  8500000.00, 'Regulatory compliance; $900k annual egress saving; 80ms latency target for 4M APAC users.',
  'Construction lead times; earthquake zone; power infrastructure dependency.',
  'user-sub2', 'user-mgmt', 'ESCALATED',
  'wf-high-value', 'step-hv-3',
  DATEADD('DAY', -10, CURRENT_TIMESTAMP), NULL, DATEADD('DAY', -2, CURRENT_TIMESTAMP),  -- breached 2 days ago
  3, 'hash-114', DATEADD('DAY', -14, CURRENT_TIMESTAMP), 'user-sub2',
  'URGENT', 2, 0, DATEADD('HOUR', -5, CURRENT_TIMESTAMP)
);

-- =========================================================================
-- APPROVED (3)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-115', 'BCMS-2026-000115',
  'Remote Work Collaboration Toolkit v2.0',
  'Upgrade collaboration stack: Microsoft 365 E5 + Teams Phone + Copilot licences for all 1,800 employees, replacing legacy PBX and fragmented communication tools.',
  'ct-tech', 'dept-it', 'bu-corp', 'cat-automation', 'AI', 90,
  'Remote-work survey shows 62% productivity loss due to tool fragmentation. PBX EOL in 6 months.',
  320000.00, '15% productivity improvement (per Forrester benchmark); PBX decommission saves $140k/year; Copilot target 30 min/employee/day saved.',
  'Change management; data-sovereignty (Copilot); Teams Phone PSTN routing.',
  'user-sub1', NULL, 'APPROVED',
  'wf-standard', NULL,
  DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP), NULL,
  3, 'hash-115', DATEADD('DAY', -25, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
),
(
  'case-116', 'BCMS-2026-000116',
  'ESG & Sustainability Reporting Automation',
  'Implement a dedicated ESG data management platform (Workiva) to automate GHG emissions data collection, TCFD alignment, and regulatory disclosures (CSRD, SEC).',
  'ct-proc', 'dept-fin', 'bu-corp', 'cat-compliance', 'AI', 85,
  'CSRD reporting mandatory from FY2025; current manual process takes 12 weeks and has material misstatement risk. Auditor has flagged data quality issues.',
  155000.00, 'Reporting cycle from 12 weeks to 3 weeks; eliminate audit findings; board ESG dashboard in real time.',
  'Data availability from Scope 3 suppliers; integration with ERP for energy data.',
  'user-sub2', NULL, 'APPROVED',
  'wf-process', NULL,
  DATEADD('DAY', -30, CURRENT_TIMESTAMP), DATEADD('DAY', -18, CURRENT_TIMESTAMP), NULL,
  2, 'hash-116', DATEADD('DAY', -35, CURRENT_TIMESTAMP), 'user-sub2',
  'HIGH', 0, 0
),
(
  'case-117', 'BCMS-2026-000117',
  'Voice Biometric Authentication for Contact Centre',
  'Deploy passive voice biometric authentication (Nuance Gatekeeper) across 14 contact-centre sites to replace knowledge-based authentication, reducing AHT and preventing voice fraud.',
  'ct-tech', 'dept-it', 'bu-na', 'cat-customer', 'AI', 78,
  'KBA auth costs 42 seconds per call (AHT impact). Voice fraud attacks increased 200% YoY. Industry: voice biometrics reduces AHT 28s and fraud attempts by 90%.',
  88000.00, 'AHT reduction saves $1.1M/year in contact-centre costs; fraud loss reduction ~$650k/year.',
  'GDPR biometric data requirements; agent retraining; vendor SLA for 99.9% uptime.',
  'user-sub1', NULL, 'APPROVED',
  'wf-standard', NULL,
  DATEADD('DAY', -40, CURRENT_TIMESTAMP), DATEADD('DAY', -28, CURRENT_TIMESTAMP), NULL,
  2, 'hash-117', DATEADD('DAY', -45, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
);

-- =========================================================================
-- REJECTED (2)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-118', 'BCMS-2026-000118',
  'Treasury Crypto Allocation — Bitcoin Reserve',
  'Allocate 2% of corporate treasury ($4M) to Bitcoin as an inflation hedge and balance-sheet diversification strategy.',
  'ct-cap', 'dept-fin', 'bu-corp', 'cat-innovation', 'Manual', NULL,
  'Several S&P 500 companies hold Bitcoin as treasury reserve. Inflation-hedge thesis supported by macroeconomic research.',
  4000000.00, 'Potential 20-40% annualised appreciation; inflation hedge; signals forward-looking balance-sheet strategy.',
  'Extreme price volatility; regulatory uncertainty; board fiduciary exposure; custodial risk.',
  'user-sub2', NULL, 'REJECTED',
  'wf-high-value', NULL,
  DATEADD('DAY', -50, CURRENT_TIMESTAMP), DATEADD('DAY', -40, CURRENT_TIMESTAMP), NULL,
  1, 'hash-118', DATEADD('DAY', -55, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 0
),
(
  'case-119', 'BCMS-2026-000119',
  'Drone Last-Mile Delivery Pilot — Urban Zones',
  'Run a 90-day drone delivery pilot in 3 urban zones covering 500 deliveries/day to validate regulatory approval pathway and customer acceptance prior to business case for full rollout.',
  'ct-prod', 'dept-ops', 'bu-emea', 'cat-innovation', 'Manual', NULL,
  'E-commerce delivery SLA failures cost $800k/year in refunds. Drone delivery could reduce last-mile cost by 60%.',
  380000.00, 'Last-mile cost reduction $2.4M/year at scale; 30-min delivery window competitive differentiator.',
  'EASA regulatory approval not yet granted; public acceptance risk; weather dependency; liability insurance unavailable.',
  'user-sub1', NULL, 'REJECTED',
  'wf-product', NULL,
  DATEADD('DAY', -60, CURRENT_TIMESTAMP), DATEADD('DAY', -48, CURRENT_TIMESTAMP), NULL,
  1, 'hash-119', DATEADD('DAY', -65, CURRENT_TIMESTAMP), 'user-sub1',
  'NORMAL', 0, 0
);

-- =========================================================================
-- CANCELLED (1)
-- =========================================================================
INSERT INTO business_case
  (case_id, case_reference_no, title, summary,
   case_type_id, department_id, business_unit_id, category_id, category_source, ai_confidence_score,
   business_justification, estimated_cost, expected_benefit, risk_assessment,
   requestor_user_id, current_owner_user_id, status_code,
   workflow_id, current_step_id, submitted_on, closed_on, sla_due_on,
   version_number, content_hash, created_on, created_by,
   priority_level, escalation_level, rework_count)
VALUES
(
  'case-120', 'BCMS-2026-000120',
  'Corporate Intranet Redesign — SharePoint Migration',
  'Redesign and migrate the corporate intranet from an outdated Confluence-based setup to SharePoint Online with modern UX, improved search, and integrated news hub.',
  'ct-tech', 'dept-marketing', 'bu-na', 'cat-customer', 'AI', 70,
  'Intranet satisfaction score 28%; 60% of employees use WhatsApp for information sharing instead. Estimated 45 min/day productivity loss per employee finding information.',
  74000.00, 'Intranet satisfaction target > 75%; reduce information-search time by 30 min/day/employee ($3.8M value).',
  'Scope creep common in intranet projects; content migration effort underestimated.',
  'user-sub2', NULL, 'CANCELLED',
  'wf-standard', NULL,
  DATEADD('DAY', -22, CURRENT_TIMESTAMP), DATEADD('DAY', -19, CURRENT_TIMESTAMP), NULL,
  1, 'hash-120', DATEADD('DAY', -24, CURRENT_TIMESTAMP), 'user-sub2',
  'NORMAL', 0, 0
);

-- =========================================================================
-- ASSIGNMENTS for in-flight cases
-- =========================================================================
INSERT INTO case_assignment (assignment_id, case_id, step_id, step_sequence, assigned_user_id, assigned_role, status, sla_due_on, created_on, created_by) VALUES
-- Under Review
('asg-103a', 'case-103', 'step-pr-1',   1, 'user-rev2', 'REVIEWER', 'PENDING', DATEADD('HOUR', 30, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
('asg-104a', 'case-104', 'step-std-1',  1, 'user-rev1', 'REVIEWER', 'PENDING', DATEADD('HOUR', 42, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
('asg-105a', 'case-105', 'step-prod-1', 1, 'user-rev1', 'REVIEWER', 'PENDING', DATEADD('HOUR', 34, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
('asg-105b', 'case-105', 'step-prod-1', 1, 'user-rev2', 'REVIEWER', 'PENDING', DATEADD('HOUR', 34, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
-- Pending Approval
('asg-106a', 'case-106', 'step-std-2',  2, 'user-app1', 'APPROVER', 'PENDING', DATEADD('HOUR', 20, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
('asg-107a', 'case-107', 'step-cap-2',  2, 'user-app2', 'APPROVER', 'PENDING', DATEADD('HOUR', 45, CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
('asg-108a', 'case-108', 'step-pr-2',   2, 'user-app1', 'APPROVER', 'PENDING', DATEADD('HOUR', 5,  CURRENT_TIMESTAMP),  CURRENT_TIMESTAMP, 'system'),
-- Escalated
('asg-113a', 'case-113', 'step-std-2',  2, 'user-mgmt', 'MANAGEMENT', 'PENDING', DATEADD('HOUR', 24, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system'),
('asg-114a', 'case-114', 'step-hv-3',   3, 'user-mgmt', 'MANAGEMENT', 'PENDING', DATEADD('HOUR', 24, CURRENT_TIMESTAMP), CURRENT_TIMESTAMP, 'system');

-- =========================================================================
-- CASE HISTORY
-- =========================================================================
INSERT INTO case_history (history_id, case_id, action_type, actor_user_id, from_status, to_status, comment, action_on, created_on, created_by) VALUES
-- case-103
('h103-1','case-103','CREATED',   'user-sub1', NULL,          'DRAFT',        'Draft created',                                    DATEADD('HOUR', -20, CURRENT_TIMESTAMP), DATEADD('HOUR', -20, CURRENT_TIMESTAMP), 'user-sub1'),
('h103-2','case-103','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW', 'Submitted for review',                             DATEADD('HOUR', -18, CURRENT_TIMESTAMP), DATEADD('HOUR', -18, CURRENT_TIMESTAMP), 'user-sub1'),
-- case-104
('h104-1','case-104','CREATED',   'user-sub1', NULL,          'DRAFT',        'Initial draft',                                    DATEADD('HOUR', -8,  CURRENT_TIMESTAMP), DATEADD('HOUR', -8,  CURRENT_TIMESTAMP), 'user-sub1'),
('h104-2','case-104','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW', 'Submitted — urgent security initiative',           DATEADD('HOUR', -6,  CURRENT_TIMESTAMP), DATEADD('HOUR', -6,  CURRENT_TIMESTAMP), 'user-sub1'),
-- case-105
('h105-1','case-105','CREATED',   'user-sub2', NULL,          'DRAFT',        'Initial draft',                                    DATEADD('HOUR', -16, CURRENT_TIMESTAMP), DATEADD('HOUR', -16, CURRENT_TIMESTAMP), 'user-sub2'),
('h105-2','case-105','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW', 'Submitted for parallel review',                    DATEADD('HOUR', -14, CURRENT_TIMESTAMP), DATEADD('HOUR', -14, CURRENT_TIMESTAMP), 'user-sub2'),
-- case-106
('h106-1','case-106','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW', 'Submitted',                                        DATEADD('DAY', -5,  CURRENT_TIMESTAMP), DATEADD('DAY', -5,  CURRENT_TIMESTAMP), 'user-sub1'),
('h106-2','case-106','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','Reviewed — strong business case, forwarding',  DATEADD('DAY', -4,  CURRENT_TIMESTAMP), DATEADD('DAY', -4,  CURRENT_TIMESTAMP), 'user-rev1'),
-- case-107
('h107-1','case-107','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW', 'Submitted',                                        DATEADD('DAY', -6,  CURRENT_TIMESTAMP), DATEADD('DAY', -6,  CURRENT_TIMESTAMP), 'user-sub2'),
('h107-2','case-107','FORWARD',   'user-rev2', 'UNDER_REVIEW','PENDING_APPROVAL','Financial model reviewed, escalated to approver', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP), 'user-rev2'),
-- case-108
('h108-1','case-108','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW', 'Submitted',                                        DATEADD('DAY', -4,  CURRENT_TIMESTAMP), DATEADD('DAY', -4,  CURRENT_TIMESTAMP), 'user-sub1'),
('h108-2','case-108','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','ESG alignment confirmed, forwarding for budget approval', DATEADD('DAY', -1, CURRENT_TIMESTAMP), DATEADD('DAY', -1, CURRENT_TIMESTAMP), 'user-rev1'),
-- case-109 clarification
('h109-1','case-109','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',       'Submitted',                                  DATEADD('DAY', -7,  CURRENT_TIMESTAMP), DATEADD('DAY', -7,  CURRENT_TIMESTAMP), 'user-sub2'),
('h109-2','case-109','CLARIFICATION','user-rev1','UNDER_REVIEW','CLARIFICATION_REQUIRED','Please clarify the supplier onboarding timeline and whether a PoC was completed with any tier-1 suppliers.', DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP), 'user-rev1'),
-- case-110 more info
('h110-1','case-110','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -10, CURRENT_TIMESTAMP), DATEADD('DAY', -10, CURRENT_TIMESTAMP), 'user-sub1'),
('h110-2','case-110','MORE_INFO', 'user-rev2', 'UNDER_REVIEW','MORE_INFO_REQUIRED','Please provide actuarial modelling of points liability and fraud risk estimates before we can proceed.', DATEADD('DAY', -8, CURRENT_TIMESTAMP), DATEADD('DAY', -8, CURRENT_TIMESTAMP), 'user-rev2'),
-- case-111 rework x1
('h111-1','case-111','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -9,  CURRENT_TIMESTAMP), DATEADD('DAY', -9,  CURRENT_TIMESTAMP), 'user-sub1'),
('h111-2','case-111','REWORK',    'user-rev2', 'UNDER_REVIEW','REWORK_REQUIRED','Risk section is too thin — vendor concentration risk needs a mitigation plan. Also add a transition SLA matrix.', DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP), 'user-rev2'),
-- case-112 rework x2
('h112-1','case-112','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', -20, CURRENT_TIMESTAMP), 'user-sub2'),
('h112-2','case-112','REWORK',    'user-rev1', 'UNDER_REVIEW','REWORK_REQUIRED','Cost estimate is immature — need vendor quote from at least 2 integrators. Parallel-run plan required.',          DATEADD('DAY', -18, CURRENT_TIMESTAMP), DATEADD('DAY', -18, CURRENT_TIMESTAMP), 'user-rev1'),
('h112-3','case-112','SUBMITTED', 'user-sub2', 'REWORK_REQUIRED','UNDER_REVIEW','Resubmitted with 3 vendor quotes and detailed parallel-run plan',                                                   DATEADD('DAY', -15, CURRENT_TIMESTAMP), DATEADD('DAY', -15, CURRENT_TIMESTAMP), 'user-sub2'),
('h112-4','case-112','REWORK',    'user-rev1', 'UNDER_REVIEW','REWORK_REQUIRED','Parallel-run plan still lacks rollback criteria and business continuity sign-off from Finance.',                    DATEADD('DAY', -12, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'user-rev1'),
-- case-113 escalated
('h113-1','case-113','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -8, CURRENT_TIMESTAMP), DATEADD('DAY', -8, CURRENT_TIMESTAMP), 'user-sub1'),
('h113-2','case-113','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','Reviewed and forwarded',                         DATEADD('DAY', -6, CURRENT_TIMESTAMP), DATEADD('DAY', -6, CURRENT_TIMESTAMP), 'user-rev1'),
('h113-3','case-113','ESCALATED', 'system',    'PENDING_APPROVAL','ESCALATED',  'Auto-escalated: SLA breached by 24.0h — escalated to MANAGEMENT (HIGH priority)', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 'system'),
-- case-114 escalated x2
('h114-1','case-114','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -14, CURRENT_TIMESTAMP), DATEADD('DAY', -14, CURRENT_TIMESTAMP), 'user-sub2'),
('h114-2','case-114','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','Reviewed — strategic necessity, urgent',          DATEADD('DAY', -12, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'user-rev1'),
('h114-3','case-114','FORWARD',   'user-app1', 'PENDING_APPROVAL','ESCALATED',  'Forwarded to executive for final sign-off',       DATEADD('DAY', -8,  CURRENT_TIMESTAMP), DATEADD('DAY', -8,  CURRENT_TIMESTAMP), 'user-app1'),
('h114-4','case-114','ESCALATED', 'system',    'ESCALATED',   'ESCALATED',      'Auto-escalated: SLA breached by 48.0h — priority raised to URGENT (level 2)',    DATEADD('HOUR', -5, CURRENT_TIMESTAMP), DATEADD('HOUR', -5, CURRENT_TIMESTAMP), 'system'),
-- case-115 approved
('h115-1','case-115','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -25, CURRENT_TIMESTAMP), DATEADD('DAY', -25, CURRENT_TIMESTAMP), 'user-sub1'),
('h115-2','case-115','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','Reviewed — strong productivity ROI',              DATEADD('DAY', -22, CURRENT_TIMESTAMP), DATEADD('DAY', -22, CURRENT_TIMESTAMP), 'user-rev1'),
('h115-3','case-115','APPROVED',  'user-app1', 'PENDING_APPROVAL','APPROVED',   'Approved. Excellent ROI and strategic fit.',       DATEADD('DAY', -12, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'user-app1'),
-- case-116 approved
('h116-1','case-116','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -35, CURRENT_TIMESTAMP), DATEADD('DAY', -35, CURRENT_TIMESTAMP), 'user-sub2'),
('h116-2','case-116','FORWARD',   'user-rev2', 'UNDER_REVIEW','PENDING_APPROVAL','Regulatory deadline is binding — approved for fast-track', DATEADD('DAY', -25, CURRENT_TIMESTAMP), DATEADD('DAY', -25, CURRENT_TIMESTAMP), 'user-rev2'),
('h116-3','case-116','APPROVED',  'user-app2', 'PENDING_APPROVAL','APPROVED',   'Approved. CSRD compliance is non-negotiable.',     DATEADD('DAY', -18, CURRENT_TIMESTAMP), DATEADD('DAY', -18, CURRENT_TIMESTAMP), 'user-app2'),
-- case-117 approved
('h117-1','case-117','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -45, CURRENT_TIMESTAMP), DATEADD('DAY', -45, CURRENT_TIMESTAMP), 'user-sub1'),
('h117-2','case-117','FORWARD',   'user-rev1', 'UNDER_REVIEW','PENDING_APPROVAL','Reviewed — fraud ROI compelling',                 DATEADD('DAY', -38, CURRENT_TIMESTAMP), DATEADD('DAY', -38, CURRENT_TIMESTAMP), 'user-rev1'),
('h117-3','case-117','APPROVED',  'user-app1', 'PENDING_APPROVAL','APPROVED',   'Approved. Clear ROI and risk reduction.',          DATEADD('DAY', -28, CURRENT_TIMESTAMP), DATEADD('DAY', -28, CURRENT_TIMESTAMP), 'user-app1'),
-- case-118 rejected
('h118-1','case-118','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -55, CURRENT_TIMESTAMP), DATEADD('DAY', -55, CURRENT_TIMESTAMP), 'user-sub2'),
('h118-2','case-118','REJECTED',  'user-rev1', 'UNDER_REVIEW','REJECTED',       'Rejected: Fiduciary risk and regulatory uncertainty render this inappropriate for corporate treasury at this time.', DATEADD('DAY', -40, CURRENT_TIMESTAMP), DATEADD('DAY', -40, CURRENT_TIMESTAMP), 'user-rev1'),
-- case-119 rejected
('h119-1','case-119','SUBMITTED', 'user-sub1', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -65, CURRENT_TIMESTAMP), DATEADD('DAY', -65, CURRENT_TIMESTAMP), 'user-sub1'),
('h119-2','case-119','FORWARD',   'user-rev2', 'UNDER_REVIEW','PENDING_APPROVAL','Interesting concept but regulatory path unclear', DATEADD('DAY', -58, CURRENT_TIMESTAMP), DATEADD('DAY', -58, CURRENT_TIMESTAMP), 'user-rev2'),
('h119-3','case-119','REJECTED',  'user-app2', 'PENDING_APPROVAL','REJECTED',   'Rejected: EASA approval not available within business planning horizon; insurance cannot be obtained.', DATEADD('DAY', -48, CURRENT_TIMESTAMP), DATEADD('DAY', -48, CURRENT_TIMESTAMP), 'user-app2'),
-- case-120 cancelled
('h120-1','case-120','SUBMITTED', 'user-sub2', 'DRAFT',       'UNDER_REVIEW',   'Submitted',                                      DATEADD('DAY', -24, CURRENT_TIMESTAMP), DATEADD('DAY', -24, CURRENT_TIMESTAMP), 'user-sub2'),
('h120-2','case-120','CANCELLED', 'user-sub2', 'UNDER_REVIEW','CANCELLED',      'Cancelled by requestor: Scope absorbed into larger Digital Workplace programme approved separately.',DATEADD('DAY', -19, CURRENT_TIMESTAMP), DATEADD('DAY', -19, CURRENT_TIMESTAMP), 'user-sub2');

-- =========================================================================
-- NOTIFICATIONS
-- =========================================================================
INSERT INTO notification (notification_id, recipient_user_id, case_id, type, title, message, is_read, link_url, created_on, created_by) VALUES
-- Reviewer assignments — unread
('n103-1', 'user-rev2', 'case-103', 'ASSIGNMENT', 'Review Required',         'Case BCMS-2026-000103 "Automated Vendor Invoice Processing" is awaiting your review.',          FALSE, '/cases/case-103', DATEADD('HOUR', -18, CURRENT_TIMESTAMP), 'system'),
('n104-1', 'user-rev1', 'case-104', 'ASSIGNMENT', 'Review Required',         'Case BCMS-2026-000104 "Zero-Trust Network Architecture" requires your review — HIGH priority.', FALSE, '/cases/case-104', DATEADD('HOUR', -6,  CURRENT_TIMESTAMP), 'system'),
('n105-1', 'user-rev1', 'case-105', 'ASSIGNMENT', 'Review Required',         'Case BCMS-2026-000105 "Digital HR Self-Service Portal" awaiting your parallel review.',         FALSE, '/cases/case-105', DATEADD('HOUR', -14, CURRENT_TIMESTAMP), 'system'),
('n105-2', 'user-rev2', 'case-105', 'ASSIGNMENT', 'Review Required',         'Case BCMS-2026-000105 "Digital HR Self-Service Portal" awaiting your parallel review.',         FALSE, '/cases/case-105', DATEADD('HOUR', -14, CURRENT_TIMESTAMP), 'system'),
-- Approver assignments — unread
('n106-1', 'user-app1', 'case-106', 'ASSIGNMENT', 'Approval Required',       'Case BCMS-2026-000106 "Enterprise Data Lake Modernisation" awaiting your approval decision.',    FALSE, '/cases/case-106', DATEADD('DAY', -4,  CURRENT_TIMESTAMP), 'system'),
('n107-1', 'user-app2', 'case-107', 'ASSIGNMENT', 'Approval Required',       'Case BCMS-2026-000107 "New Market Entry — Southeast Asia" awaiting your approval.',             FALSE, '/cases/case-107', DATEADD('DAY', -3,  CURRENT_TIMESTAMP), 'system'),
('n108-1', 'user-app1', 'case-108', 'ASSIGNMENT', 'Approval Required — SLA at Risk', 'Case BCMS-2026-000108 "Fleet Electrification Programme" SLA expires in ~5 hours.',      FALSE, '/cases/case-108', DATEADD('HOUR', -1,  CURRENT_TIMESTAMP), 'system'),
-- Clarification / More-info sent back to requestor — read
('n109-1', 'user-sub2', 'case-109', 'INFO',       'Clarification Requested', 'Your case BCMS-2026-000109 "Blockchain Supply Chain" requires clarification before review can proceed.', TRUE, '/cases/case-109', DATEADD('DAY', -5, CURRENT_TIMESTAMP), 'system'),
('n110-1', 'user-sub1', 'case-110', 'INFO',       'More Information Required','Your case BCMS-2026-000110 "Customer Loyalty Platform" needs additional information.',          TRUE, '/cases/case-110', DATEADD('DAY', -8, CURRENT_TIMESTAMP), 'system'),
-- Rework — read
('n111-1', 'user-sub1', 'case-111', 'INFO',       'Rework Required',         'Your case BCMS-2026-000111 "MSP Vendor Consolidation" has been returned for rework.',            TRUE, '/cases/case-111', DATEADD('DAY', -6, CURRENT_TIMESTAMP), 'system'),
('n112-1', 'user-sub2', 'case-112', 'INFO',       'Rework Required (2nd time)','Case BCMS-2026-000112 "COBOL Migration" returned for a second round of rework.',               TRUE, '/cases/case-112', DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'system'),
-- Escalation alerts
('n113-1', 'user-mgmt', 'case-113', 'ESCALATION', 'Escalated Case Assigned', 'Case BCMS-2026-000113 "Global Payroll Platform Upgrade" escalated to you — HIGH priority, SLA breached.', FALSE, '/cases/case-113', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 'system'),
('n113-2', 'user-admin','case-113', 'ESCALATION', 'SLA Breach — Action Required','Case BCMS-2026-000113 has breached SLA and been escalated. Please monitor.',                FALSE, '/cases/case-113', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 'system'),
('n113-3', 'user-sub1', 'case-113', 'ESCALATION', 'Case Escalated',          'Your case BCMS-2026-000113 has been escalated for faster resolution. Trigger: SLA_BREACH.',     FALSE, '/cases/case-113', DATEADD('HOUR', -2, CURRENT_TIMESTAMP), 'system'),
('n114-1', 'user-mgmt', 'case-114', 'ESCALATION', 'Escalated Case Assigned', 'Case BCMS-2026-000114 "APAC Data Centre" escalated to you — URGENT priority, level 2.',         FALSE, '/cases/case-114', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), 'system'),
('n114-2', 'user-admin','case-114', 'ESCALATION', 'URGENT SLA Breach',       'Case BCMS-2026-000114 has breached SLA twice and been escalated to level 2. Immediate action needed.', FALSE, '/cases/case-114', DATEADD('HOUR', -5, CURRENT_TIMESTAMP), 'system'),
-- Approval outcomes — read
('n115-1', 'user-sub1', 'case-115', 'INFO', 'Case Approved',  'Your case BCMS-2026-000115 "Remote Work Toolkit v2.0" has been approved. Congratulations!',  TRUE, '/cases/case-115', DATEADD('DAY', -12, CURRENT_TIMESTAMP), 'system'),
('n116-1', 'user-sub2', 'case-116', 'INFO', 'Case Approved',  'Your case BCMS-2026-000116 "ESG Reporting Automation" has been approved.',                    TRUE, '/cases/case-116', DATEADD('DAY', -18, CURRENT_TIMESTAMP), 'system'),
('n117-1', 'user-sub1', 'case-117', 'INFO', 'Case Approved',  'Your case BCMS-2026-000117 "Voice Biometric Authentication" has been approved.',              TRUE, '/cases/case-117', DATEADD('DAY', -28, CURRENT_TIMESTAMP), 'system'),
-- Rejected — read
('n118-1', 'user-sub2', 'case-118', 'INFO', 'Case Rejected',  'Your case BCMS-2026-000118 "Treasury Crypto Allocation" has been rejected. See reviewer comments.', TRUE, '/cases/case-118', DATEADD('DAY', -40, CURRENT_TIMESTAMP), 'system'),
('n119-1', 'user-sub1', 'case-119', 'INFO', 'Case Rejected',  'Your case BCMS-2026-000119 "Drone Last-Mile Delivery" has been rejected.',                    TRUE, '/cases/case-119', DATEADD('DAY', -48, CURRENT_TIMESTAMP), 'system');