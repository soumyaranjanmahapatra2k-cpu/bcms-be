-- ==========================================================================
-- V7: Restructure master data tables
-- - Replace UUID PKs with auto-increment BIGINT primary keys
-- - Add code + description columns
-- - Migrate data with generated codes
-- - Convert all FK references (business_case, app_user, workflow_definition,
--   routing_rule) from VARCHAR UUID to BIGINT
-- Target: H2 in MySQL compatibility mode
-- ==========================================================================

-- ---- 1. DEPARTMENT_MASTER ----

ALTER TABLE department_master RENAME TO department_master_old;
ALTER TABLE department_master_old DROP CONSTRAINT IF EXISTS uk_department_name;
ALTER TABLE department_master_old DROP CONSTRAINT IF EXISTS uk_department_code;

CREATE TABLE department_master (
    department_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_name        VARCHAR(120)  NOT NULL,
    department_code        VARCHAR(50)   NOT NULL,
    department_description VARCHAR(255),
    is_active              BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at             TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by             VARCHAR(255)  NOT NULL DEFAULT 'SYSTEM',
    updated_at             TIMESTAMP,
    updated_by             VARCHAR(255),
    CONSTRAINT uk_department_name UNIQUE (department_name),
    CONSTRAINT uk_department_code UNIQUE (department_code)
);
CREATE INDEX idx_department_code   ON department_master(department_code);
CREATE INDEX idx_department_active ON department_master(is_active);

INSERT INTO department_master (department_name, department_code, department_description, is_active, created_at, created_by)
SELECT department_name,
       CONCAT('DEPT-',
              CASE department_name
                WHEN 'Information Technology' THEN 'IT'
                WHEN 'Finance'                THEN 'FIN'
                WHEN 'Human Resources'        THEN 'HR'
                WHEN 'Operations'             THEN 'OPS'
                WHEN 'Marketing'              THEN 'MKT'
                WHEN 'Legal'                  THEN 'LGL'
                WHEN 'Sales'                  THEN 'SLS'
                WHEN 'Research & Development' THEN 'RD'
                ELSE UPPER(SUBSTRING(REPLACE(department_name, ' ', ''), 1, 3))
              END),
       NULL,
       active_flag,
       created_on,
       created_by
FROM department_master_old;


-- ---- 2. BUSINESS_UNIT_MASTER ----

ALTER TABLE business_unit_master RENAME TO business_unit_master_old;
ALTER TABLE business_unit_master_old DROP CONSTRAINT IF EXISTS uk_bu_name;
ALTER TABLE business_unit_master_old DROP CONSTRAINT IF EXISTS uk_bu_code;

CREATE TABLE business_unit_master (
    business_unit_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_unit_name        VARCHAR(120)  NOT NULL,
    business_unit_code        VARCHAR(50)   NOT NULL,
    business_unit_description VARCHAR(255),
    is_active                 BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at                TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by                VARCHAR(255)  NOT NULL DEFAULT 'SYSTEM',
    updated_at                TIMESTAMP,
    updated_by                VARCHAR(255),
    CONSTRAINT uk_bu_name UNIQUE (business_unit_name),
    CONSTRAINT uk_bu_code UNIQUE (business_unit_code)
);
CREATE INDEX idx_bu_code   ON business_unit_master(business_unit_code);
CREATE INDEX idx_bu_active ON business_unit_master(is_active);

INSERT INTO business_unit_master (business_unit_name, business_unit_code, business_unit_description, is_active, created_at, created_by)
SELECT business_unit_name,
       CONCAT('BU-',
              CASE business_unit_name
                WHEN 'Corporate'      THEN 'CORP'
                WHEN 'North America'  THEN 'NA'
                WHEN 'EMEA'           THEN 'EMEA'
                WHEN 'APAC'           THEN 'APAC'
                WHEN 'Latin America'  THEN 'LA'
                ELSE UPPER(SUBSTRING(REPLACE(business_unit_name, ' ', ''), 1, 3))
              END),
       NULL,
       active_flag,
       created_on,
       created_by
FROM business_unit_master_old;


-- ---- 3. BUSINESS_CASE_TYPE ----

ALTER TABLE business_case_type RENAME TO business_case_type_old;
ALTER TABLE business_case_type_old DROP CONSTRAINT IF EXISTS uk_case_type_name;
ALTER TABLE business_case_type_old DROP CONSTRAINT IF EXISTS uk_case_type_code;

CREATE TABLE business_case_type (
    case_type_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    type_name    VARCHAR(120)  NOT NULL,
    type_code    VARCHAR(50)   NOT NULL,
    description  VARCHAR(255),
    is_active    BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by   VARCHAR(255)  NOT NULL DEFAULT 'SYSTEM',
    updated_at   TIMESTAMP,
    updated_by   VARCHAR(255),
    CONSTRAINT uk_case_type_name UNIQUE (type_name),
    CONSTRAINT uk_case_type_code UNIQUE (type_code)
);
CREATE INDEX idx_case_type_code   ON business_case_type(type_code);
CREATE INDEX idx_case_type_active ON business_case_type(is_active);

INSERT INTO business_case_type (type_name, type_code, description, is_active, created_at, created_by)
SELECT type_name,
       CONCAT('CT-',
              CASE type_name
                WHEN 'Capital Investment'     THEN 'CI'
                WHEN 'Technology Initiative'  THEN 'TECH'
                WHEN 'Process Improvement'    THEN 'PI'
                WHEN 'New Product Proposal'   THEN 'NP'
                WHEN 'Operational Expense'    THEN 'OE'
                ELSE UPPER(SUBSTRING(REPLACE(type_name, ' ', ''), 1, 3))
              END),
       description,
       active_flag,
       created_on,
       created_by
FROM business_case_type_old;


-- ---- 4. IDEA_CATEGORY ----

ALTER TABLE idea_category RENAME TO idea_category_old;
ALTER TABLE idea_category_old DROP CONSTRAINT IF EXISTS uk_category_name;
ALTER TABLE idea_category_old DROP CONSTRAINT IF EXISTS uk_category_code;

CREATE TABLE idea_category (
    category_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name        VARCHAR(120)  NOT NULL,
    category_code        VARCHAR(50)   NOT NULL,
    category_description VARCHAR(255),
    source_type          VARCHAR(30)   NOT NULL DEFAULT 'Manual',
    is_active            BOOLEAN       NOT NULL DEFAULT TRUE,
    keywords             TEXT,
    created_at           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by           VARCHAR(255)  NOT NULL DEFAULT 'SYSTEM',
    updated_at           TIMESTAMP,
    updated_by           VARCHAR(255),
    CONSTRAINT uk_category_name UNIQUE (category_name),
    CONSTRAINT uk_category_code UNIQUE (category_code)
);
CREATE INDEX idx_category_code        ON idea_category(category_code);
CREATE INDEX idx_category_active      ON idea_category(is_active);
CREATE INDEX idx_category_source_type ON idea_category(source_type);

INSERT INTO idea_category (category_name, category_code, category_description, source_type, is_active, keywords, created_at, created_by)
SELECT category_name,
       CONCAT('CAT-',
              CASE category_name
                WHEN 'Automation'          THEN 'AUTO'
                WHEN 'Cost Saving'         THEN 'CS'
                WHEN 'Revenue Growth'      THEN 'RG'
                WHEN 'Compliance / Risk'   THEN 'CR'
                WHEN 'Customer Experience' THEN 'CX'
                WHEN 'Infrastructure'      THEN 'INFRA'
                WHEN 'Innovation'          THEN 'INN'
                ELSE UPPER(SUBSTRING(REPLACE(category_name, ' ', ''), 1, 3))
              END),
       NULL,
       source_type,
       active_flag,
       keywords,
       created_on,
       created_by
FROM idea_category_old;


-- ---- 5. STATUS_MASTER ----

ALTER TABLE status_master RENAME TO status_master_old;
ALTER TABLE status_master_old DROP CONSTRAINT IF EXISTS uk_status_code;

CREATE TABLE status_master (
    status_id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    status_code   VARCHAR(40)   NOT NULL,
    display_name  VARCHAR(120)  NOT NULL,
    description   VARCHAR(255),
    is_terminal   BOOLEAN       NOT NULL DEFAULT FALSE,
    display_order INT           NOT NULL DEFAULT 0,
    is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by    VARCHAR(255)  NOT NULL DEFAULT 'SYSTEM',
    updated_at    TIMESTAMP,
    updated_by    VARCHAR(255),
    CONSTRAINT uk_status_code UNIQUE (status_code)
);
CREATE INDEX idx_status_code          ON status_master(status_code);
CREATE INDEX idx_status_active        ON status_master(is_active);
CREATE INDEX idx_status_display_order ON status_master(display_order);

INSERT INTO status_master (status_code, display_name, description, is_terminal, display_order, is_active, created_at, created_by)
VALUES
  ('DRAFT',                    'Draft',                    'Case created, not yet submitted',                        FALSE, 1,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('SUBMITTED',                'Submitted',                'Submitted for routing',                                  FALSE, 2,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('UNDER_REVIEW',             'Under Review',             'Being reviewed',                                         FALSE, 3,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('CLARIFICATION_REQUIRED',   'Clarification Required',   'Reviewer or approver needs clarification from requestor', FALSE, 4,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('MORE_INFO_REQUIRED',       'More Info Required',       'More information needed from requestor',                  FALSE, 5,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('REWORK_REQUIRED',          'Rework Required',          'Case returned for rework',                               FALSE, 6,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('PENDING_APPROVAL',         'Pending Approval',         'Waiting for approver decision',                          FALSE, 7,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('ESCALATED',                'Escalated',                'Case escalated to higher authority',                     FALSE, 8,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('APPROVED',                 'Approved',                 'Case approved',                                          TRUE,  9,  TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('REJECTED',                 'Rejected',                 'Case rejected',                                          TRUE,  10, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('CANCELLED',                'Cancelled',                'Case cancelled by requestor',                            TRUE,  11, TRUE, CURRENT_TIMESTAMP, 'SYSTEM'),
  ('CLOSED',                   'Closed',                   'Case closed by admin',                                   TRUE,  12, TRUE, CURRENT_TIMESTAMP, 'SYSTEM');

DROP TABLE status_master_old;


-- ==========================================================================
-- 6. CONVERT FK REFERENCES: business_case
-- ==========================================================================

-- department_id: VARCHAR(36) UUID -> BIGINT
ALTER TABLE business_case ADD COLUMN department_id_new BIGINT;
UPDATE business_case SET department_id_new = (
    SELECT dm.department_id FROM department_master dm
    INNER JOIN department_master_old dmo ON dm.department_name = dmo.department_name
    WHERE dmo.department_id = business_case.department_id
);
ALTER TABLE business_case DROP COLUMN department_id;
ALTER TABLE business_case ALTER COLUMN department_id_new RENAME TO department_id;

-- business_unit_id: VARCHAR(36) UUID -> BIGINT
ALTER TABLE business_case ADD COLUMN business_unit_id_new BIGINT;
UPDATE business_case SET business_unit_id_new = (
    SELECT bm.business_unit_id FROM business_unit_master bm
    INNER JOIN business_unit_master_old bmo ON bm.business_unit_name = bmo.business_unit_name
    WHERE bmo.business_unit_id = business_case.business_unit_id
);
ALTER TABLE business_case DROP COLUMN business_unit_id;
ALTER TABLE business_case ALTER COLUMN business_unit_id_new RENAME TO business_unit_id;

-- case_type_id: VARCHAR(36) UUID -> BIGINT
ALTER TABLE business_case ADD COLUMN case_type_id_new BIGINT;
UPDATE business_case SET case_type_id_new = (
    SELECT ct.case_type_id FROM business_case_type ct
    INNER JOIN business_case_type_old cto ON ct.type_name = cto.type_name
    WHERE cto.case_type_id = business_case.case_type_id
);
ALTER TABLE business_case DROP COLUMN case_type_id;
ALTER TABLE business_case ALTER COLUMN case_type_id_new RENAME TO case_type_id;

-- category_id: VARCHAR(36) UUID -> BIGINT (nullable)
ALTER TABLE business_case ADD COLUMN category_id_new BIGINT;
UPDATE business_case SET category_id_new = (
    SELECT ic.category_id FROM idea_category ic
    INNER JOIN idea_category_old ico ON ic.category_name = ico.category_name
    WHERE ico.category_id = business_case.category_id
) WHERE category_id IS NOT NULL;
ALTER TABLE business_case DROP COLUMN category_id;
ALTER TABLE business_case ALTER COLUMN category_id_new RENAME TO category_id;


-- ==========================================================================
-- 7. CONVERT FK REFERENCES: app_user
-- ==========================================================================

ALTER TABLE app_user ADD COLUMN department_id_new BIGINT;
UPDATE app_user SET department_id_new = (
    SELECT dm.department_id FROM department_master dm
    INNER JOIN department_master_old dmo ON dm.department_name = dmo.department_name
    WHERE dmo.department_id = app_user.department_id
);
ALTER TABLE app_user DROP COLUMN department_id;
ALTER TABLE app_user ALTER COLUMN department_id_new RENAME TO department_id;

ALTER TABLE app_user ADD COLUMN business_unit_id_new BIGINT;
UPDATE app_user SET business_unit_id_new = (
    SELECT bm.business_unit_id FROM business_unit_master bm
    INNER JOIN business_unit_master_old bmo ON bm.business_unit_name = bmo.business_unit_name
    WHERE bmo.business_unit_id = app_user.business_unit_id
);
ALTER TABLE app_user DROP COLUMN business_unit_id;
ALTER TABLE app_user ALTER COLUMN business_unit_id_new RENAME TO business_unit_id;


-- ==========================================================================
-- 8. CONVERT FK REFERENCES: workflow_definition
-- ==========================================================================

ALTER TABLE workflow_definition ADD COLUMN case_type_id_new BIGINT;
UPDATE workflow_definition SET case_type_id_new = (
    SELECT ct.case_type_id FROM business_case_type ct
    INNER JOIN business_case_type_old cto ON ct.type_name = cto.type_name
    WHERE cto.case_type_id = workflow_definition.case_type_id
);
ALTER TABLE workflow_definition DROP COLUMN case_type_id;
ALTER TABLE workflow_definition ALTER COLUMN case_type_id_new RENAME TO case_type_id;


-- ==========================================================================
-- 9. CONVERT FK REFERENCES: routing_rule
-- ==========================================================================

-- case_type_id (nullable)
ALTER TABLE routing_rule ADD COLUMN case_type_id_new BIGINT;
UPDATE routing_rule SET case_type_id_new = (
    SELECT ct.case_type_id FROM business_case_type ct
    INNER JOIN business_case_type_old cto ON ct.type_name = cto.type_name
    WHERE cto.case_type_id = routing_rule.case_type_id
) WHERE case_type_id IS NOT NULL;
ALTER TABLE routing_rule DROP COLUMN case_type_id;
ALTER TABLE routing_rule ALTER COLUMN case_type_id_new RENAME TO case_type_id;

-- category_id (nullable)
ALTER TABLE routing_rule ADD COLUMN category_id_new BIGINT;
UPDATE routing_rule SET category_id_new = (
    SELECT ic.category_id FROM idea_category ic
    INNER JOIN idea_category_old ico ON ic.category_name = ico.category_name
    WHERE ico.category_id = routing_rule.category_id
) WHERE category_id IS NOT NULL;
ALTER TABLE routing_rule DROP COLUMN category_id;
ALTER TABLE routing_rule ALTER COLUMN category_id_new RENAME TO category_id;

-- department_id (nullable)
ALTER TABLE routing_rule ADD COLUMN department_id_new BIGINT;
UPDATE routing_rule SET department_id_new = (
    SELECT dm.department_id FROM department_master dm
    INNER JOIN department_master_old dmo ON dm.department_name = dmo.department_name
    WHERE dmo.department_id = routing_rule.department_id
) WHERE department_id IS NOT NULL;
ALTER TABLE routing_rule DROP COLUMN department_id;
ALTER TABLE routing_rule ALTER COLUMN department_id_new RENAME TO department_id;

-- business_unit_id (nullable)
ALTER TABLE routing_rule ADD COLUMN business_unit_id_new BIGINT;
UPDATE routing_rule SET business_unit_id_new = (
    SELECT bm.business_unit_id FROM business_unit_master bm
    INNER JOIN business_unit_master_old bmo ON bm.business_unit_name = bmo.business_unit_name
    WHERE bmo.business_unit_id = routing_rule.business_unit_id
) WHERE business_unit_id IS NOT NULL;
ALTER TABLE routing_rule DROP COLUMN business_unit_id;
ALTER TABLE routing_rule ALTER COLUMN business_unit_id_new RENAME TO business_unit_id;


-- ==========================================================================
-- 10. DROP OLD TABLES (after all FK conversions)
-- ==========================================================================

DROP TABLE department_master_old;
DROP TABLE business_unit_master_old;
DROP TABLE business_case_type_old;
DROP TABLE idea_category_old;