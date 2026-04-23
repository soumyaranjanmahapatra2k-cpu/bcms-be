package com.bcms.modules.workflow.engine;

/**
 * How a workflow step resolves WHO should be assigned. Stored as a string in
 * {@code workflow_step.assignee_resolver_type} so values stay human-readable in SQL.
 */
public enum AssigneeResolverType {
    /** Case requestor's reporting manager (or previous actor's manager if cascade). */
    REPORTING_MANAGER,
    /** Head of the case's department. */
    DEPARTMENT_HEAD,
    /** Head of the case's business unit. */
    BUSINESS_UNIT_HEAD,
    /** All users with role {@code value} AND department = case.department. */
    ROLE_IN_DEPARTMENT,
    /** All users with role {@code value} AND business-unit = case.businessUnit. */
    ROLE_IN_BUSINESS_UNIT,
    /** All users with role {@code value} globally (legacy behaviour). */
    ROLE_GLOBAL,
    /** Role taken from case category (or case type as fallback), resolved as ROLE_GLOBAL. */
    FUNCTIONAL_TEAM,
    /** Explicit CSV of user-ids in {@code value}. */
    USER_DIRECT;

    public static AssigneeResolverType parse(String v) {
        if (v == null || v.isBlank()) return ROLE_GLOBAL;
        try { return valueOf(v.trim().toUpperCase()); }
        catch (IllegalArgumentException ex) { return ROLE_GLOBAL; }
    }
}
