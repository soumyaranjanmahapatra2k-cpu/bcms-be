-- =========================================================================
-- BCMS V4: Priority + Escalation tracking + SLA enforcement support
-- Adds business-priority, escalation accounting, SLA warning de-dup,
-- and rework counter to business_case so the SLA scheduler and
-- enterprise escalation flow can operate.
-- =========================================================================

ALTER TABLE business_case ADD COLUMN priority_level VARCHAR(20) DEFAULT 'NORMAL';
ALTER TABLE business_case ADD COLUMN escalation_level INT NOT NULL DEFAULT 0;
ALTER TABLE business_case ADD COLUMN last_escalated_on TIMESTAMP;
ALTER TABLE business_case ADD COLUMN sla_warning_sent_on TIMESTAMP;
ALTER TABLE business_case ADD COLUMN rework_count INT NOT NULL DEFAULT 0;

CREATE INDEX idx_case_priority ON business_case(priority_level);
CREATE INDEX idx_case_sla_due  ON business_case(sla_due_on);

-- Backfill existing cases as NORMAL priority
UPDATE business_case SET priority_level = 'NORMAL' WHERE priority_level IS NULL;
