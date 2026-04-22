-- V6: Add MORE_INFO to allowed_actions for approval steps that were missing it
-- This fixes: "Action MORE_INFO not allowed at step Approver Decision"

UPDATE workflow_step SET allowed_actions = 'APPROVE,REJECT,REWORK,CLARIFICATION,MORE_INFO'
WHERE step_id IN ('step-std-2', 'step-cap-2') AND allowed_actions = 'APPROVE,REJECT,REWORK,CLARIFICATION';

UPDATE workflow_step SET allowed_actions = 'APPROVE,REJECT,REWORK,MORE_INFO'
WHERE step_id IN ('step-pr-2', 'step-prod-2') AND allowed_actions = 'APPROVE,REJECT,REWORK';

UPDATE workflow_step SET allowed_actions = 'APPROVE,REJECT,MORE_INFO'
WHERE step_id IN ('step-hv-2') AND allowed_actions = 'APPROVE,REJECT';
