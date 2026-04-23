package com.bcms.modules.workflow.engine;

import com.bcms.modules.cases.entity.BusinessCase;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Evaluates a simple, safe condition expression against a {@link BusinessCase}.
 *
 * <p>Grammar:
 * <pre>
 *   expr  := atom ((AND|OR) atom)*
 *   atom  := IDENTIFIER OP VALUE | '(' expr ')'
 *   OP    := == | != | > | < | >= | <= | IN
 *   VALUE := number | 'string' | "string" | (csv)
 * </pre>
 *
 * <p>Identifiers: {@code estimatedCost, categoryCode, caseTypeCode, departmentCode,
 * businessUnitCode, priorityLevel, status, reworkCount}. Unknown identifiers evaluate
 * to null (comparison is false unless checking {@code == null}).
 *
 * <p>Returns true when the expression is null/blank (no condition means always run).
 * On parse error: logs a warning and returns false (caller decides how to handle).
 */
@Slf4j
public final class StepConditionEvaluator {

    private StepConditionEvaluator() {}

    public static boolean evaluate(String expression, Context ctx) {
        if (expression == null || expression.isBlank()) return true;
        try {
            Parser p = new Parser(expression);
            boolean result = p.expr(ctx);
            p.expectEnd();
            return result;
        } catch (RuntimeException ex) {
            log.warn("Condition expression '{}' failed to evaluate: {}", expression, ex.getMessage());
            return false;
        }
    }

    /** Fields the expression can reference. Use the builder on the record to construct. */
    public record Context(
            BigDecimal estimatedCost,
            String categoryCode,
            String caseTypeCode,
            String departmentCode,
            String businessUnitCode,
            String priorityLevel,
            String status,
            Integer reworkCount) {

        public Object resolve(String id) {
            return switch (id) {
                case "estimatedCost"    -> estimatedCost;
                case "categoryCode"     -> categoryCode;
                case "caseTypeCode"     -> caseTypeCode;
                case "departmentCode"   -> departmentCode;
                case "businessUnitCode" -> businessUnitCode;
                case "priorityLevel"    -> priorityLevel;
                case "status"           -> status;
                case "reworkCount"      -> reworkCount;
                default                 -> null;
            };
        }
    }

    /* ----------------------- Parser (recursive descent) ----------------------- */

    private static final class Parser {
        private final String src;
        private int pos = 0;

        Parser(String s) { this.src = s; }

        boolean expr(Context ctx) {
            boolean left = atom(ctx);
            while (true) {
                skip();
                String op = peekKeyword();
                if ("AND".equalsIgnoreCase(op)) {
                    consume(op.length());
                    boolean right = atom(ctx);
                    left = left && right;
                } else if ("OR".equalsIgnoreCase(op)) {
                    consume(op.length());
                    boolean right = atom(ctx);
                    left = left || right;
                } else {
                    return left;
                }
            }
        }

        boolean atom(Context ctx) {
            skip();
            if (peek() == '(') {
                consume(1);
                boolean inner = expr(ctx);
                skip();
                if (peek() != ')') throw new RuntimeException("Expected ')' at " + pos);
                consume(1);
                return inner;
            }
            String id = readIdentifier();
            skip();
            String op = readOp();
            skip();
            return compare(ctx.resolve(id), op, readValue());
        }

        void expectEnd() {
            skip();
            if (pos < src.length()) throw new RuntimeException("Unexpected trailing input at " + pos);
        }

        /* -------- lexer helpers -------- */

        char peek() { return pos < src.length() ? src.charAt(pos) : '\0'; }

        String peekKeyword() {
            int start = pos;
            while (start < src.length() && Character.isLetter(src.charAt(start))) start++;
            return src.substring(pos, start);
        }

        void consume(int n) { pos += n; }

        void skip() { while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) pos++; }

        String readIdentifier() {
            skip();
            int start = pos;
            while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos)) || src.charAt(pos) == '_')) pos++;
            if (start == pos) throw new RuntimeException("Expected identifier at " + pos);
            return src.substring(start, pos);
        }

        String readOp() {
            skip();
            // two-char first
            if (pos + 1 < src.length()) {
                String two = src.substring(pos, pos + 2);
                if (two.equals("==") || two.equals("!=") || two.equals(">=") || two.equals("<=")) {
                    pos += 2;
                    return two;
                }
            }
            if (pos < src.length()) {
                char c = src.charAt(pos);
                if (c == '>' || c == '<') { pos++; return String.valueOf(c); }
            }
            // keyword IN
            String kw = peekKeyword();
            if ("IN".equalsIgnoreCase(kw)) { pos += kw.length(); return "IN"; }
            throw new RuntimeException("Expected operator at " + pos);
        }

        Object readValue() {
            skip();
            char c = peek();
            if (c == '\'' || c == '"') return readQuoted(c);
            if (c == '(') return readCsv();
            // number or unquoted bareword
            int start = pos;
            while (pos < src.length()
                    && !Character.isWhitespace(src.charAt(pos))
                    && src.charAt(pos) != ')'
                    && src.charAt(pos) != '(') pos++;
            String raw = src.substring(start, pos);
            if (raw.isEmpty()) throw new RuntimeException("Expected value at " + pos);
            try { return new BigDecimal(raw); } catch (NumberFormatException ignored) { return raw; }
        }

        String readQuoted(char quote) {
            pos++; // opening
            int start = pos;
            while (pos < src.length() && src.charAt(pos) != quote) pos++;
            if (pos >= src.length()) throw new RuntimeException("Unterminated string");
            String out = src.substring(start, pos);
            pos++; // closing
            return out;
        }

        List<String> readCsv() {
            pos++; // (
            List<String> items = new ArrayList<>();
            while (true) {
                skip();
                char c = peek();
                if (c == ')') { pos++; return items; }
                if (c == '\'' || c == '"') items.add(readQuoted(c));
                else {
                    int start = pos;
                    while (pos < src.length() && src.charAt(pos) != ',' && src.charAt(pos) != ')') pos++;
                    items.add(src.substring(start, pos).trim());
                }
                skip();
                if (peek() == ',') { pos++; }
            }
        }

        /* -------- comparator -------- */

        @SuppressWarnings("unchecked")
        boolean compare(Object left, String op, Object right) {
            if ("IN".equals(op)) {
                if (!(right instanceof List<?> list)) return false;
                return list.stream().anyMatch(v -> eq(left, v));
            }
            if ("==".equals(op)) return eq(left, right);
            if ("!=".equals(op)) return !eq(left, right);
            // numeric ops
            BigDecimal l = toDecimal(left);
            BigDecimal r = toDecimal(right);
            if (l == null || r == null) return false;
            int cmp = l.compareTo(r);
            return switch (op) {
                case ">"  -> cmp > 0;
                case "<"  -> cmp < 0;
                case ">=" -> cmp >= 0;
                case "<=" -> cmp <= 0;
                default   -> false;
            };
        }

        boolean eq(Object a, Object b) {
            if (a == null || b == null) return a == b;
            if (a instanceof BigDecimal || b instanceof BigDecimal) {
                BigDecimal x = toDecimal(a);
                BigDecimal y = toDecimal(b);
                return x != null && y != null && x.compareTo(y) == 0;
            }
            return Objects.equals(String.valueOf(a), String.valueOf(b));
        }

        BigDecimal toDecimal(Object o) {
            if (o == null) return null;
            if (o instanceof BigDecimal b) return b;
            if (o instanceof Number n) return new BigDecimal(n.toString());
            try { return new BigDecimal(o.toString()); } catch (NumberFormatException e) { return null; }
        }
    }
}
