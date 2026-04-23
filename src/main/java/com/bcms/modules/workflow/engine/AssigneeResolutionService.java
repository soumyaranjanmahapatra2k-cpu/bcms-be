package com.bcms.modules.workflow.engine;

import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.masterdata.entity.BusinessUnit;
import com.bcms.modules.masterdata.entity.CaseType;
import com.bcms.modules.masterdata.entity.Department;
import com.bcms.modules.masterdata.entity.IdeaCategory;
import com.bcms.modules.masterdata.repository.BusinessUnitRepository;
import com.bcms.modules.masterdata.repository.CaseTypeRepository;
import com.bcms.modules.masterdata.repository.DepartmentRepository;
import com.bcms.modules.masterdata.repository.IdeaCategoryRepository;
import com.bcms.modules.user.entity.User;
import com.bcms.modules.user.repository.UserRepository;
import com.bcms.modules.user.repository.UserRoleRepository;
import com.bcms.modules.workflow.entity.WorkflowStep;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;

/**
 * Resolves the list of user-ids that should be assigned to a given workflow step
 * based on the step's {@code assigneeResolverType} and the case context. Always
 * uses targeted, indexed queries — no full-table scans.
 *
 * <p>Returns a de-duplicated list preserving insertion order. Inactive users are
 * excluded at the query level. Empty return means "no assignee found" and the
 * engine decides whether to skip (optional step) or fail.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssigneeResolutionService {

    private final UserRepository userRepo;
    private final UserRoleRepository userRoleRepo;
    private final DepartmentRepository deptRepo;
    private final BusinessUnitRepository buRepo;
    private final IdeaCategoryRepository categoryRepo;
    private final CaseTypeRepository caseTypeRepo;

    /**
     * Resolve assignees for the given step.
     *
     * @param c            the case being routed
     * @param step         the workflow step
     * @param previousActorUserId the previous step's actor (used by REPORTING_MANAGER with cascade).
     *                            May be null — fallback is the case requestor.
     */
    public Resolution resolve(BusinessCase c, WorkflowStep step, String previousActorUserId) {
        AssigneeResolverType type = AssigneeResolverType.parse(step.getAssigneeResolverType());
        String value = step.getAssigneeResolverValue();

        return switch (type) {
            case REPORTING_MANAGER     -> resolveReportingManager(c, step, previousActorUserId);
            case DEPARTMENT_HEAD       -> resolveDepartmentHead(c);
            case BUSINESS_UNIT_HEAD    -> resolveBusinessUnitHead(c);
            case ROLE_IN_DEPARTMENT    -> single(type, value,
                    userRoleRepo.findActiveUserIdsByRoleAndDepartment(requireRole(value, step), c.getDepartmentId()));
            case ROLE_IN_BUSINESS_UNIT -> single(type, value,
                    userRoleRepo.findActiveUserIdsByRoleAndBusinessUnit(requireRole(value, step), c.getBusinessUnitId()));
            case ROLE_GLOBAL           -> single(type, value,
                    userRoleRepo.findActiveUserIdsByRole(requireRole(value, step)));
            case FUNCTIONAL_TEAM       -> resolveFunctionalTeam(c, value);
            case USER_DIRECT           -> resolveUserDirect(value);
        };
    }

    /* ------------------------ Individual resolvers ------------------------ */

    private Resolution resolveReportingManager(BusinessCase c, WorkflowStep step, String previousActorUserId) {
        String base = (step.isCascadeManager() && previousActorUserId != null)
                ? previousActorUserId
                : c.getRequestorUserId();
        if (base == null) return empty(AssigneeResolverType.REPORTING_MANAGER, "no base user");

        Optional<String> mgr = userRepo.findManagerUserIdByUserId(base).filter(s -> !s.isBlank());
        if (mgr.isPresent()) {
            return new Resolution(AssigneeResolverType.REPORTING_MANAGER,
                    "manager of " + base, List.of(mgr.get()), List.of());
        }
        // Fallback: department head
        log.info("No manager for user {} — falling back to department head", base);
        Resolution dh = resolveDepartmentHead(c);
        return new Resolution(AssigneeResolverType.REPORTING_MANAGER,
                "manager missing → dept head fallback", dh.userIds(),
                append(dh.fallbacks(), "REPORTING_MANAGER→DEPARTMENT_HEAD"));
    }

    private Resolution resolveDepartmentHead(BusinessCase c) {
        if (c.getDepartmentId() == null) return empty(AssigneeResolverType.DEPARTMENT_HEAD, "case has no department");

        Optional<Department> dept = deptRepo.findById(c.getDepartmentId());
        String head = dept.map(Department::getHeadUserId).filter(s -> s != null && !s.isBlank()).orElse(null);
        if (head != null) {
            return new Resolution(AssigneeResolverType.DEPARTMENT_HEAD,
                    "head of " + dept.get().getDepartmentName(), List.of(head), List.of());
        }
        // Fallback: any active user in dept with is_department_head flag
        List<String> flagged = userRepo.findDepartmentHeadUserIds(c.getDepartmentId());
        if (!flagged.isEmpty()) {
            return new Resolution(AssigneeResolverType.DEPARTMENT_HEAD,
                    "no head_user_id set — using flagged heads", flagged,
                    List.of("DEPARTMENT_HEAD→FLAGGED_USERS"));
        }
        return empty(AssigneeResolverType.DEPARTMENT_HEAD, "no head configured for department " + c.getDepartmentId());
    }

    private Resolution resolveBusinessUnitHead(BusinessCase c) {
        if (c.getBusinessUnitId() == null) return empty(AssigneeResolverType.BUSINESS_UNIT_HEAD, "case has no BU");
        Optional<BusinessUnit> bu = buRepo.findById(c.getBusinessUnitId());
        String head = bu.map(BusinessUnit::getHeadUserId).filter(s -> s != null && !s.isBlank()).orElse(null);
        if (head != null) {
            return new Resolution(AssigneeResolverType.BUSINESS_UNIT_HEAD,
                    "head of " + bu.get().getBusinessUnitName(), List.of(head), List.of());
        }
        return empty(AssigneeResolverType.BUSINESS_UNIT_HEAD, "no head configured for BU " + c.getBusinessUnitId());
    }

    private Resolution resolveFunctionalTeam(BusinessCase c, String overrideRole) {
        // Priority: category.functional_team_role → caseType.functional_team_role → step value
        String role = null;
        String source = null;
        if (c.getCategoryId() != null) {
            role = categoryRepo.findById(c.getCategoryId())
                    .map(IdeaCategory::getFunctionalTeamRole).filter(s -> s != null && !s.isBlank()).orElse(null);
            if (role != null) source = "category.functional_team_role";
        }
        if (role == null && c.getCaseTypeId() != null) {
            role = caseTypeRepo.findById(c.getCaseTypeId())
                    .map(CaseType::getFunctionalTeamRole).filter(s -> s != null && !s.isBlank()).orElse(null);
            if (role != null) source = "caseType.functional_team_role";
        }
        if (role == null && overrideRole != null && !overrideRole.isBlank()) {
            role = overrideRole;
            source = "step.assigneeResolverValue";
        }
        if (role == null) return empty(AssigneeResolverType.FUNCTIONAL_TEAM, "no functional team role resolved");

        // Scope to case's department if possible; otherwise global
        List<String> ids = userRoleRepo.findActiveUserIdsByRoleAndDepartment(role, c.getDepartmentId());
        if (ids.isEmpty()) {
            ids = userRoleRepo.findActiveUserIdsByRole(role);
            return new Resolution(AssigneeResolverType.FUNCTIONAL_TEAM,
                    source + " = " + role + " (global fallback)", dedupe(ids),
                    List.of("FUNCTIONAL_TEAM→ROLE_GLOBAL"));
        }
        return new Resolution(AssigneeResolverType.FUNCTIONAL_TEAM,
                source + " = " + role, dedupe(ids), List.of());
    }

    private Resolution resolveUserDirect(String csv) {
        if (csv == null || csv.isBlank()) return empty(AssigneeResolverType.USER_DIRECT, "no user ids configured");
        List<String> raw = Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isBlank()).toList();
        // Filter to active users only
        List<User> users = userRepo.findAllByIdIn(raw);
        List<String> active = users.stream()
                .filter(u -> "ACTIVE".equals(u.getStatus()))
                .map(User::getUserId).toList();
        if (active.isEmpty()) return empty(AssigneeResolverType.USER_DIRECT, "configured users not active or missing");
        return new Resolution(AssigneeResolverType.USER_DIRECT,
                "explicit list (" + active.size() + " active)", dedupe(active), List.of());
    }

    /* ------------------------ Helpers ------------------------ */

    private static Resolution single(AssigneeResolverType t, String value, List<String> ids) {
        if (ids == null || ids.isEmpty()) return empty(t, "no users with role " + value);
        return new Resolution(t, "role " + value, dedupe(ids), List.of());
    }

    private static Resolution empty(AssigneeResolverType t, String reason) {
        return new Resolution(t, reason, List.of(), List.of());
    }

    private static List<String> dedupe(List<String> ids) {
        return new ArrayList<>(new LinkedHashSet<>(ids));
    }

    private static List<String> append(List<String> list, String item) {
        List<String> out = new ArrayList<>(list);
        out.add(item);
        return out;
    }

    private static String requireRole(String value, WorkflowStep step) {
        if (value == null || value.isBlank())
            throw new IllegalStateException("Step '" + step.getStepName() + "' has role-based resolver but no role value");
        return value;
    }

    /**
     * Outcome of resolving assignees.
     *
     * @param resolverType what strategy was used
     * @param reason       human-readable summary (for history/logs)
     * @param userIds      assignees (may be empty — caller handles)
     * @param fallbacks    list of fallback transitions used (audit trail)
     */
    public record Resolution(AssigneeResolverType resolverType, String reason,
                             List<String> userIds, List<String> fallbacks) {
        public boolean isEmpty() { return userIds == null || userIds.isEmpty(); }
    }
}
