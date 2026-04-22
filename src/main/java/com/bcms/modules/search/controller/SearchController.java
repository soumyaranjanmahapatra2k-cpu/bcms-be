package com.bcms.modules.search.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.dto.PageResponse;
import com.bcms.modules.cases.dto.CaseListItem;
import com.bcms.modules.cases.service.CaseService;
import com.bcms.modules.masterdata.entity.*;
import com.bcms.modules.masterdata.repository.*;
import com.bcms.modules.user.dto.UserDto;
import com.bcms.modules.user.service.UserService;
import com.bcms.modules.workflow.entity.WorkflowDefinition;
import com.bcms.modules.workflow.repository.WorkflowDefinitionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
public class SearchController {

    private final CaseService caseService;
    private final UserService userService;
    private final WorkflowDefinitionRepository workflowRepo;
    private final DepartmentRepository departmentRepo;
    private final BusinessUnitRepository businessUnitRepo;
    private final CaseTypeRepository caseTypeRepo;
    private final IdeaCategoryRepository categoryRepo;

    @GetMapping("/cases")
    public ApiResponse<PageResponse<CaseListItem>> cases(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String requestor,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.of(caseService.search(requestor, status, q, PageRequest.of(page, size))));
    }

    /** Unified global search across all entities */
    @GetMapping
    public ApiResponse<Map<String, Object>> globalSearch(@RequestParam String q) {
        if (q == null || q.isBlank() || q.length() < 2) {
            return ApiResponse.ok(Map.of("cases", List.of(), "users", List.of(), "workflows", List.of(), "masterData", List.of()));
        }
        String term = q.trim();
        String lower = term.toLowerCase();

        // Cases (top 5)
        var casePage = caseService.search(null, null, term, PageRequest.of(0, 5));
        List<CaseListItem> cases = casePage.getContent();

        // Users (top 5)
        var userPage = userService.search(term, null, PageRequest.of(0, 5));
        List<UserDto> users = userPage.getContent();

        // Workflows (in-memory filter, small dataset)
        List<Map<String, Object>> workflows = workflowRepo.findAll().stream()
                .filter(w -> w.getWorkflowName().toLowerCase().contains(lower))
                .limit(5)
                .map(w -> Map.<String, Object>of(
                        "id", w.getWorkflowId(),
                        "name", w.getWorkflowName(),
                        "active", w.isActiveFlag(),
                        "type", "workflow"))
                .toList();

        // Master Data (merge departments, BUs, case types, categories)
        List<Map<String, Object>> masterData = new ArrayList<>();
        departmentRepo.findAllByOrderByDepartmentNameAsc().stream()
                .filter(d -> d.getDepartmentName().toLowerCase().contains(lower))
                .limit(3)
                .forEach(d -> masterData.add(Map.of("id", d.getDepartmentId(), "name", d.getDepartmentName(), "type", "department")));
        businessUnitRepo.findAllByOrderByBusinessUnitNameAsc().stream()
                .filter(b -> b.getBusinessUnitName().toLowerCase().contains(lower))
                .limit(3)
                .forEach(b -> masterData.add(Map.of("id", b.getBusinessUnitId(), "name", b.getBusinessUnitName(), "type", "business-unit")));
        caseTypeRepo.findAllByOrderByTypeNameAsc().stream()
                .filter(c -> c.getTypeName().toLowerCase().contains(lower))
                .limit(3)
                .forEach(c -> masterData.add(Map.of("id", c.getCaseTypeId(), "name", c.getTypeName(), "type", "case-type")));
        categoryRepo.findAllByOrderByCategoryNameAsc().stream()
                .filter(c -> c.getCategoryName().toLowerCase().contains(lower))
                .limit(3)
                .forEach(c -> masterData.add(Map.of("id", c.getCategoryId(), "name", c.getCategoryName(), "type", "category")));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("cases", cases);
        result.put("users", users);
        result.put("workflows", workflows);
        result.put("masterData", masterData);
        return ApiResponse.ok(result);
    }
}
