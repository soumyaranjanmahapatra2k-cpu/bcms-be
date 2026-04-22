package com.bcms.modules.workflow.engine;

import com.bcms.modules.cases.entity.BusinessCase;

/**
 * Centralised priority handling for business cases.
 * Escalation auto-raises priority one level (NORMAL → HIGH → URGENT, capped).
 */
public final class PriorityResolver {
    private PriorityResolver() {}

    public static final String LOW    = "LOW";
    public static final String NORMAL = "NORMAL";
    public static final String HIGH   = "HIGH";
    public static final String URGENT = "URGENT";

    public static String raise(String current) {
        if (current == null || NORMAL.equalsIgnoreCase(current) || LOW.equalsIgnoreCase(current)) return HIGH;
        if (HIGH.equalsIgnoreCase(current)) return URGENT;
        return URGENT;
    }

    public static String normalize(String current) {
        if (current == null || current.isBlank()) return NORMAL;
        String u = current.toUpperCase();
        return switch (u) {
            case LOW, NORMAL, HIGH, URGENT -> u;
            default -> NORMAL;
        };
    }

    /** SLA reset multiplier per priority level — URGENT cases get tighter SLA than baseline. */
    public static double slaMultiplier(String priority) {
        String p = normalize(priority);
        return switch (p) {
            case URGENT -> 0.25; // tighten window aggressively
            case HIGH   -> 0.5;
            case LOW    -> 2.0;
            default     -> 1.0;
        };
    }

    public static void apply(BusinessCase c, String newPriority) {
        c.setPriorityLevel(normalize(newPriority));
    }
}
