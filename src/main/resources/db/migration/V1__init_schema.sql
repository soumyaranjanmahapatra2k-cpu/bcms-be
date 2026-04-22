-- =========================================================================
-- BCMS Initial Schema  (V1)
-- Target: H2 in MySQL compatibility mode (DATABASE_TO_LOWER=TRUE)
-- Designed to be portable to MySQL 8.x and PostgreSQL with minimal changes.
-- =========================================================================

CREATE TABLE app_user (
    user_id           VARCHAR(36)  NOT NULL PRIMARY KEY,
    employee_code     VARCHAR(50),
    full_name         VARCHAR(150) NOT NULL,
    email             VARCHAR(150) NOT NULL,
    password_hash     VARCHAR(255) NOT NULL,
    department_id     VARCHAR(36),
    business_unit_id  VARCHAR(36),
    status            VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
    last_login_on     TIMESTAMP,
    created_on        TIMESTAMP    NOT NULL,
    created_by        VARCHAR(36)  NOT NULL,
    updated_on        TIMESTAMP,
    updated_by        VARCHAR(36),
    version_lock      BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_user_email      UNIQUE (email),
    CONSTRAINT uk_employee_code   UNIQUE (employee_code)
);

CREATE TABLE role_master (
    role_id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    role_name        VARCHAR(80)  NOT NULL,
    role_description VARCHAR(255),
    active_flag      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on       TIMESTAMP    NOT NULL,
    created_by       VARCHAR(36)  NOT NULL,
    updated_on       TIMESTAMP,
    updated_by       VARCHAR(36),
    version_lock     BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_role_name UNIQUE (role_name)
);

CREATE TABLE user_role (
    user_role_id   VARCHAR(36) NOT NULL PRIMARY KEY,
    user_id        VARCHAR(36) NOT NULL,
    role_id        VARCHAR(36) NOT NULL,
    effective_from TIMESTAMP,
    effective_to   TIMESTAMP,
    created_on     TIMESTAMP   NOT NULL,
    created_by     VARCHAR(36) NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT         NOT NULL DEFAULT 0
);
CREATE INDEX idx_userrole_user ON user_role(user_id);
CREATE INDEX idx_userrole_role ON user_role(role_id);

CREATE TABLE user_delegation (
    delegation_id      VARCHAR(36) NOT NULL PRIMARY KEY,
    delegator_user_id  VARCHAR(36) NOT NULL,
    delegate_user_id   VARCHAR(36) NOT NULL,
    effective_from     TIMESTAMP   NOT NULL,
    effective_to       TIMESTAMP   NOT NULL,
    reason             VARCHAR(500),
    active_flag        BOOLEAN     NOT NULL DEFAULT TRUE,
    created_on         TIMESTAMP   NOT NULL,
    created_by         VARCHAR(36) NOT NULL,
    updated_on         TIMESTAMP,
    updated_by         VARCHAR(36),
    version_lock       BIGINT         NOT NULL DEFAULT 0
);
CREATE INDEX idx_delegation_delegate ON user_delegation(delegate_user_id);

-- ----------- Master Data -----------
CREATE TABLE department_master (
    department_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    department_name VARCHAR(120) NOT NULL,
    active_flag     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on      TIMESTAMP    NOT NULL,
    created_by      VARCHAR(36)  NOT NULL,
    updated_on      TIMESTAMP,
    updated_by      VARCHAR(36),
    version_lock    BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_department_name UNIQUE (department_name)
);

CREATE TABLE business_unit_master (
    business_unit_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    business_unit_name VARCHAR(120) NOT NULL,
    active_flag        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on         TIMESTAMP    NOT NULL,
    created_by         VARCHAR(36)  NOT NULL,
    updated_on         TIMESTAMP,
    updated_by         VARCHAR(36),
    version_lock       BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_bu_name UNIQUE (business_unit_name)
);

CREATE TABLE business_case_type (
    case_type_id VARCHAR(36)  NOT NULL PRIMARY KEY,
    type_name    VARCHAR(120) NOT NULL,
    description  VARCHAR(255),
    active_flag  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on   TIMESTAMP    NOT NULL,
    created_by   VARCHAR(36)  NOT NULL,
    updated_on   TIMESTAMP,
    updated_by   VARCHAR(36),
    version_lock BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_case_type_name UNIQUE (type_name)
);

CREATE TABLE status_master (
    status_code    VARCHAR(40)  NOT NULL PRIMARY KEY,
    display_name   VARCHAR(120) NOT NULL,
    description    VARCHAR(255),
    is_terminal    BOOLEAN      NOT NULL DEFAULT FALSE,
    active_flag    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on     TIMESTAMP    NOT NULL,
    created_by     VARCHAR(36)  NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT          NOT NULL DEFAULT 0
);

CREATE TABLE idea_category (
    category_id        VARCHAR(36)  NOT NULL PRIMARY KEY,
    category_name      VARCHAR(120) NOT NULL,
    source_type        VARCHAR(20)  NOT NULL,
    admin_override_flag BOOLEAN     NOT NULL DEFAULT FALSE,
    active_flag        BOOLEAN      NOT NULL DEFAULT TRUE,
    keywords           TEXT,
    created_on         TIMESTAMP    NOT NULL,
    created_by         VARCHAR(36)  NOT NULL,
    updated_on         TIMESTAMP,
    updated_by         VARCHAR(36),
    version_lock       BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_category_name UNIQUE (category_name)
);

-- ----------- Workflow -----------
CREATE TABLE workflow_definition (
    workflow_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    workflow_name VARCHAR(150) NOT NULL,
    case_type_id  VARCHAR(36)  NOT NULL,
    version       INT          NOT NULL,
    active_flag   BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on    TIMESTAMP    NOT NULL,
    created_by    VARCHAR(36)  NOT NULL,
    updated_on    TIMESTAMP,
    updated_by    VARCHAR(36),
    version_lock  BIGINT          NOT NULL DEFAULT 0
);

CREATE TABLE workflow_step (
    step_id              VARCHAR(36)  NOT NULL PRIMARY KEY,
    workflow_id          VARCHAR(36)  NOT NULL,
    step_name            VARCHAR(120) NOT NULL,
    sequence_no          INT          NOT NULL,
    approval_type        VARCHAR(20)  NOT NULL,  -- Review, Approval, FinalApproval
    is_parallel          BOOLEAN      NOT NULL DEFAULT FALSE,
    parallel_strategy    VARCHAR(10),            -- ANY, ALL
    parallel_group_code  VARCHAR(60),
    approver_role        VARCHAR(60),
    sla_hours            INT,
    escalation_rule_id   VARCHAR(36),
    allowed_actions      VARCHAR(500),
    created_on           TIMESTAMP    NOT NULL,
    created_by           VARCHAR(36)  NOT NULL,
    updated_on           TIMESTAMP,
    updated_by           VARCHAR(36),
    version_lock         BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_step_workflow ON workflow_step(workflow_id);
CREATE INDEX idx_step_seq      ON workflow_step(workflow_id, sequence_no);

CREATE TABLE routing_rule (
    routing_rule_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    rule_name         VARCHAR(150),
    rule_description  VARCHAR(255),
    workflow_id       VARCHAR(36)  NOT NULL,
    case_type_id      VARCHAR(36),
    category_id       VARCHAR(36),
    department_id     VARCHAR(36),
    business_unit_id  VARCHAR(36),
    cost_from         DECIMAL(18,2),
    cost_to           DECIMAL(18,2),
    priority_order    INT          NOT NULL DEFAULT 100,
    active_flag       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on        TIMESTAMP    NOT NULL,
    created_by        VARCHAR(36)  NOT NULL,
    updated_on        TIMESTAMP,
    updated_by        VARCHAR(36),
    version_lock      BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_rr_priority ON routing_rule(priority_order);
CREATE INDEX idx_rr_active   ON routing_rule(active_flag);

CREATE TABLE escalation_rule (
    escalation_rule_id VARCHAR(36)  NOT NULL PRIMARY KEY,
    rule_name          VARCHAR(150),
    trigger_type       VARCHAR(30)  NOT NULL,  -- SLA_BREACH, MANUAL, PRIORITY_RULE
    sla_hours          INT,
    escalate_to_role   VARCHAR(60),
    escalation_level   INT          NOT NULL DEFAULT 1,
    active_flag        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_on         TIMESTAMP    NOT NULL,
    created_by         VARCHAR(36)  NOT NULL,
    updated_on         TIMESTAMP,
    updated_by         VARCHAR(36),
    version_lock       BIGINT          NOT NULL DEFAULT 0
);

-- ----------- Cases -----------
CREATE TABLE business_case (
    case_id              VARCHAR(36)  NOT NULL PRIMARY KEY,
    case_reference_no    VARCHAR(40)  NOT NULL,
    title                VARCHAR(250) NOT NULL,
    summary              VARCHAR(1000) NOT NULL,
    case_type_id         VARCHAR(36)  NOT NULL,
    department_id        VARCHAR(36)  NOT NULL,
    business_unit_id     VARCHAR(36)  NOT NULL,
    category_id          VARCHAR(36),
    category_source      VARCHAR(20),
    ai_confidence_score  INT,
    business_justification TEXT,
    estimated_cost       DECIMAL(18,2),
    expected_benefit     VARCHAR(1000),
    risk_assessment      TEXT,
    requestor_user_id    VARCHAR(36)  NOT NULL,
    current_owner_user_id VARCHAR(36),
    status_code          VARCHAR(40)  NOT NULL,
    workflow_id          VARCHAR(36),
    current_step_id      VARCHAR(36),
    submitted_on         TIMESTAMP,
    closed_on            TIMESTAMP,
    sla_due_on           TIMESTAMP,
    version_number       INT          NOT NULL DEFAULT 1,
    content_hash         VARCHAR(128),
    created_on           TIMESTAMP    NOT NULL,
    created_by           VARCHAR(36)  NOT NULL,
    updated_on           TIMESTAMP,
    updated_by           VARCHAR(36),
    version_lock         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_case_reference UNIQUE (case_reference_no)
);
CREATE INDEX idx_case_status    ON business_case(status_code);
CREATE INDEX idx_case_requestor ON business_case(requestor_user_id);
CREATE INDEX idx_case_dept      ON business_case(department_id);
CREATE INDEX idx_case_type      ON business_case(case_type_id);
CREATE INDEX idx_case_hash      ON business_case(content_hash);

CREATE TABLE case_attachment (
    attachment_id  VARCHAR(36)  NOT NULL PRIMARY KEY,
    case_id        VARCHAR(36)  NOT NULL,
    file_name      VARCHAR(255) NOT NULL,
    file_path      VARCHAR(500) NOT NULL,
    content_type   VARCHAR(120),
    file_size      BIGINT,
    created_on     TIMESTAMP    NOT NULL,
    created_by     VARCHAR(36)  NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_att_case ON case_attachment(case_id);

CREATE TABLE case_comment (
    comment_id     VARCHAR(36)  NOT NULL PRIMARY KEY,
    case_id        VARCHAR(36)  NOT NULL,
    author_user_id VARCHAR(36)  NOT NULL,
    comment_text   TEXT         NOT NULL,
    comment_type   VARCHAR(30),
    created_on     TIMESTAMP    NOT NULL,
    created_by     VARCHAR(36)  NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_comment_case ON case_comment(case_id);

CREATE TABLE case_assignment (
    assignment_id          VARCHAR(36)  NOT NULL PRIMARY KEY,
    case_id                VARCHAR(36)  NOT NULL,
    step_id                VARCHAR(36)  NOT NULL,
    step_sequence          INT          NOT NULL,
    assigned_user_id       VARCHAR(36)  NOT NULL,
    assigned_role          VARCHAR(60),
    status                 VARCHAR(20)  NOT NULL,  -- PENDING, COMPLETED, SKIPPED, REASSIGNED
    decision               VARCHAR(30),            -- FORWARD, APPROVE, REJECT, MORE_INFO, REWORK, CLARIFICATION
    decision_comment       TEXT,
    decision_on            TIMESTAMP,
    delegated_from_user_id VARCHAR(36),
    sla_due_on             TIMESTAMP,
    created_on             TIMESTAMP    NOT NULL,
    created_by             VARCHAR(36)  NOT NULL,
    updated_on             TIMESTAMP,
    updated_by             VARCHAR(36),
    version_lock           BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_assign_case ON case_assignment(case_id);
CREATE INDEX idx_assign_user ON case_assignment(assigned_user_id);
CREATE INDEX idx_assign_step ON case_assignment(case_id, step_id);

CREATE TABLE case_history (
    history_id     VARCHAR(36)  NOT NULL PRIMARY KEY,
    case_id        VARCHAR(36)  NOT NULL,
    action_type    VARCHAR(50)  NOT NULL,
    actor_user_id  VARCHAR(36)  NOT NULL,
    from_status    VARCHAR(40),
    to_status      VARCHAR(40),
    comment        TEXT,
    action_on      TIMESTAMP    NOT NULL,
    created_on     TIMESTAMP    NOT NULL,
    created_by     VARCHAR(36)  NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_history_case ON case_history(case_id);

-- ----------- Notifications & Audit -----------
CREATE TABLE notification (
    notification_id   VARCHAR(36)  NOT NULL PRIMARY KEY,
    recipient_user_id VARCHAR(36)  NOT NULL,
    case_id           VARCHAR(36),
    type              VARCHAR(30)  NOT NULL,
    title             VARCHAR(200) NOT NULL,
    message           VARCHAR(1000) NOT NULL,
    is_read           BOOLEAN      NOT NULL DEFAULT FALSE,
    link_url          VARCHAR(500),
    created_on        TIMESTAMP    NOT NULL,
    created_by        VARCHAR(36)  NOT NULL,
    updated_on        TIMESTAMP,
    updated_by        VARCHAR(36),
    version_lock      BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_notif_user ON notification(recipient_user_id);
CREATE INDEX idx_notif_read ON notification(is_read);

CREATE TABLE audit_log (
    audit_id       VARCHAR(36)  NOT NULL PRIMARY KEY,
    actor_user_id  VARCHAR(36)  NOT NULL,
    action_type    VARCHAR(50)  NOT NULL,
    entity_type    VARCHAR(50)  NOT NULL,
    entity_id      VARCHAR(36),
    details        TEXT,
    ip_address     VARCHAR(64),
    action_on      TIMESTAMP    NOT NULL,
    created_on     TIMESTAMP    NOT NULL,
    created_by     VARCHAR(36)  NOT NULL,
    updated_on     TIMESTAMP,
    updated_by     VARCHAR(36),
    version_lock   BIGINT          NOT NULL DEFAULT 0
);
CREATE INDEX idx_audit_actor  ON audit_log(actor_user_id);
CREATE INDEX idx_audit_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_action ON audit_log(action_type);
