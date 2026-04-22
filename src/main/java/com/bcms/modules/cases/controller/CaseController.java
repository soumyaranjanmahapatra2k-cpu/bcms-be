package com.bcms.modules.cases.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.dto.PageResponse;
import com.bcms.modules.cases.dto.*;
import com.bcms.modules.cases.service.CaseService;
import com.bcms.modules.workflow.dto.ReassignRequest;
import com.bcms.modules.workflow.dto.WorkflowActionRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/cases")
@RequiredArgsConstructor
public class CaseController {

    private final CaseService service;

    @GetMapping
    public ApiResponse<PageResponse<CaseListItem>> list(
            @RequestParam(required = false) String requestorUserId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdOn,desc") String sort) {
        String[] s = sort.split(",");
        Sort sortObj = Sort.by(s.length > 1 && "asc".equalsIgnoreCase(s[1]) ? Sort.Order.asc(s[0]) : Sort.Order.desc(s[0]));
        return ApiResponse.ok(PageResponse.of(service.search(requestorUserId, status, q, PageRequest.of(page, size, sortObj))));
    }

    @GetMapping("/my")
    public ApiResponse<PageResponse<CaseListItem>> my(@RequestParam(defaultValue = "0") int page,
                                                       @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.of(service.myCases(PageRequest.of(page, size, Sort.by("createdOn").descending()))));
    }

    @GetMapping("/queue/review")
    @PreAuthorize("hasAnyRole('REVIEWER','ADMIN')")
    public ApiResponse<PageResponse<CaseListItem>> reviewQueue(@RequestParam(defaultValue = "0") int page,
                                                                @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.of(service.reviewQueue(PageRequest.of(page, size))));
    }

    @GetMapping("/queue/approval")
    @PreAuthorize("hasAnyRole('APPROVER','ADMIN')")
    public ApiResponse<PageResponse<CaseListItem>> approvalQueue(@RequestParam(defaultValue = "0") int page,
                                                                  @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(PageResponse.of(service.approvalQueue(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    public ApiResponse<CaseResponse> get(@PathVariable String id) {
        return ApiResponse.ok(service.get(id));
    }

    @GetMapping("/{id}/timeline")
    public ApiResponse<List<CaseTimelineEntry>> timeline(@PathVariable String id) {
        return ApiResponse.ok(service.timeline(id));
    }

    @GetMapping("/{id}/comments")
    public ApiResponse<List<CommentDto>> comments(@PathVariable String id) {
        return ApiResponse.ok(service.comments(id));
    }

    @PostMapping("/{id}/comments")
    public ApiResponse<CommentDto> addComment(@PathVariable String id, @Valid @RequestBody CommentRequest req) {
        return ApiResponse.ok("Comment posted successfully", service.addComment(id, req));
    }

    @PostMapping
    public ApiResponse<CaseResponse> create(@Valid @RequestBody CaseCreateRequest req) {
        return ApiResponse.ok("Draft case created successfully", service.createDraft(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<CaseResponse> update(@PathVariable String id, @RequestBody CaseUpdateRequest req) {
        return ApiResponse.ok("Changes saved", service.update(id, req));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<CaseResponse> submit(@PathVariable String id) {
        return ApiResponse.ok("Case submitted for review", service.submit(id));
    }

    @PostMapping("/{id}/action")
    public ApiResponse<CaseResponse> action(@PathVariable String id, @Valid @RequestBody WorkflowActionRequest req) {
        String msg = switch (req.action().toUpperCase()) {
            case "APPROVE"       -> "Case approved";
            case "REJECT"        -> "Case rejected";
            case "FORWARD"       -> "Case forwarded to next step";
            case "REWORK"        -> "Returned to requestor for rework";
            case "CLARIFICATION" -> "Clarification requested from requestor";
            case "MORE_INFO"     -> "Additional information requested";
            case "ESCALATE"      -> "Case escalated to higher authority";
            default              -> req.action() + " applied";
        };
        return ApiResponse.ok(msg, service.performAction(id, req.action(), req.comment()));
    }

    @PostMapping("/{id}/reassign")
    @PreAuthorize("hasAnyRole('ADMIN','REVIEWER','APPROVER')")
    public ApiResponse<CaseResponse> reassign(@PathVariable String id, @Valid @RequestBody ReassignRequest req) {
        return ApiResponse.ok("Case reassigned successfully", service.reassign(id, req.toUserId(), req.reason()));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<CaseResponse> cancel(@PathVariable String id, @RequestBody(required = false) java.util.Map<String, String> body) {
        String reason = body == null ? null : body.get("reason");
        return ApiResponse.ok("Case cancelled", service.cancel(id, reason));
    }

    @PostMapping("/duplicate-check")
    public ApiResponse<DuplicateCheckResponse> duplicate(@Valid @RequestBody DuplicateCheckRequest req) {
        return ApiResponse.ok(service.checkDuplicate(req));
    }
}
