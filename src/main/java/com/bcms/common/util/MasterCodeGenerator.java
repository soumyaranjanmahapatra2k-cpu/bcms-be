package com.bcms.common.util;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Generates short unique codes from entity names.
 * <p>
 * Examples:
 * <ul>
 *   <li>"Human Resources" → "DEPT-HR"</li>
 *   <li>"Information Technology" → "DEPT-IT"</li>
 *   <li>"Finance" → "DEPT-FIN"</li>
 *   <li>"Cost Saving" → "CAT-CS"</li>
 * </ul>
 */
public final class MasterCodeGenerator {

    private static final Set<String> STOP_WORDS = Set.of(
            "and", "or", "the", "of", "for", "in", "on", "at", "to", "a", "an", "&"
    );

    private MasterCodeGenerator() {
        // utility class
    }

    /**
     * Generate a code from the given prefix and name.
     *
     * @param prefix e.g. "DEPT", "BU", "CT", "CAT"
     * @param name   the entity name, e.g. "Human Resources"
     * @return e.g. "DEPT-HR"
     */
    public static String generate(String prefix, String name) {
        if (prefix == null || prefix.isBlank()) {
            throw new IllegalArgumentException("Prefix must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be blank");
        }

        String cleaned = name.trim().replaceAll("[^a-zA-Z0-9\\s]", " ").replaceAll("\\s+", " ").trim();
        String[] words = cleaned.split("\\s+");

        // Filter out stop words
        String[] significant = Arrays.stream(words)
                .filter(w -> !STOP_WORDS.contains(w.toLowerCase()))
                .toArray(String[]::new);

        // If all words were stop words, fall back to original
        if (significant.length == 0) {
            significant = words;
        }

        String code;
        if (significant.length == 1) {
            // Single word: take first 3 characters (or whole word if shorter)
            code = significant[0].substring(0, Math.min(3, significant[0].length())).toUpperCase();
        } else {
            // Multi-word: take first letter of each significant word
            code = Arrays.stream(significant)
                    .map(w -> w.substring(0, 1).toUpperCase())
                    .collect(Collectors.joining());
        }

        return prefix.toUpperCase() + "-" + code;
    }

    /**
     * Generate a unique code, appending a numeric suffix if needed.
     *
     * @param prefix       e.g. "DEPT"
     * @param name         e.g. "Human Resources"
     * @param existsCheck  function that returns true if the code already exists
     * @return a unique code like "DEPT-HR" or "DEPT-HR2" if "DEPT-HR" exists
     */
    public static String generateUnique(String prefix, String name, java.util.function.Predicate<String> existsCheck) {
        String baseCode = generate(prefix, name);

        if (!existsCheck.test(baseCode)) {
            return baseCode;
        }

        // Append incrementing suffix
        for (int i = 2; i <= 999; i++) {
            String candidate = baseCode + i;
            if (!existsCheck.test(candidate)) {
                return candidate;
            }
        }

        throw new IllegalStateException("Could not generate unique code for prefix=" + prefix + ", name=" + name);
    }
}
