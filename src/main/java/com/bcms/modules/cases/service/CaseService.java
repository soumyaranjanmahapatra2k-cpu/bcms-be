package com.bcms.modules.cases.service;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.common.util.CaseReferenceGenerator;
import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.audit.service.AuditService;
import com.bcms.modules.cases.dto.*;
import com.bcms.modules.cases.entity.BusinessCase;
import com.bcms.modules.cases.entity.CaseAttachment;
import com.bcms.modules.cases.entity.CaseComment;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import com.bcms.modules.cases.repository.CaseAttachmentRepository;
import com.bcms.modules.cases.repository.CaseCommentRepository;
import com.bcms.modules.masterdata.repository.*;
import com.bcms.modules.user.repository.UserRepository;
import com.bcms.modules.workflow.engine.WorkflowEngine;
import com.bcms.modules.workflow.entity.CaseAssignment;
import com.bcms.modules.workflow.entity.CaseHistory;
import com.bcms.modules.workflow.repository.CaseAssignmentRepository;
import com.bcms.modules.workflow.repository.CaseHistoryRepository;
import com.bcms.modules.workflow.repository.WorkflowStepRepository;
import com.bcms.modules.workflow.service.SlaService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CaseService {

    private final BusinessCaseRepository repo;
    private final CaseAttachmentRepository attRepo;
    private final CaseCommentRepository commentRepo;
    private final CaseAssignmentRepository assignmentRepo;
    private final CaseHistoryRepository historyRepo;
    private final WorkflowStepRepository stepRepo;
    private final UserRepository userRepo;
    private final DepartmentRepository deptRepo;
    private final BusinessUnitRepository buRepo;
    private final CaseTypeRepository caseTypeRepo;
    private final IdeaCategoryRepository categoryRepo;
    private final WorkflowEngine engine;
    private final SlaService slaService;
    private final AuditService auditService;

    /* --------------------------------- Queries --------------------------------- */

    @Transactional(readOnly = true)
    public Page<CaseListItem> search(String requestorUserId, String status, String q, Pageable pageable) {
        return repo.search(requestorUserId, status, q, pageable).map(this::toListItem);
    }

    @Transactional(readOnly = true)
    public Page<CaseListItem> myCases(Pageable p) {
        return search(SecurityUtil.currentUserId(), null, null, p);
    }

    @Transactional(readOnly = true)
    public Page<CaseListItem> reviewQueue(Pageable p) {
        return repo.findQueueForUser(List.of("UNDER_REVIEW"), SecurityUtil.currentUserId(), p).map(this::toListItem);
    }

    @Transactional(readOnly = true)
    public Page<CaseListItem> approvalQueue(Pageable p) {
        return repo.findQueueForUser(List.of("PENDING_APPROVAL"), SecurityUtil.currentUserId(), p).map(this::toListItem);
    }

    @Transactional(readOnly = true)
    public CaseResponse get(String id) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        return toResponse(c);
    }

    @Transactional(readOnly = true)
    public List<CaseTimelineEntry> timeline(String caseId) {
        return historyRepo.findByCaseIdOrderByActionOnAsc(caseId).stream().map(this::toEntry).toList();
    }

    @Transactional(readOnly = true)
    public List<CommentDto> comments(String caseId) {
        return commentRepo.findByCaseIdOrderByCreatedOnAsc(caseId).stream().map(this::toComment).toList();
    }

    @Transactional(readOnly = true)
    public DuplicateCheckResponse checkDuplicate(DuplicateCheckRequest req) {
        String hash = sha256(req.title().toLowerCase().trim() + "|" + req.summary().toLowerCase().trim());
        List<CaseListItem> matches = repo.findDuplicates(hash, SecurityUtil.currentUserId()).stream()
                .map(this::toListItem).toList();
        return new DuplicateCheckResponse(!matches.isEmpty(), matches);
    }

    /* --------------------------------- Mutations --------------------------------- */

    @Transactional
    public CaseResponse createDraft(CaseCreateRequest r) {
        validateRefs(r.caseTypeId(), r.departmentId(), r.businessUnitId(), r.categoryId());
        BusinessCase c = BusinessCase.builder()
                .caseReferenceNo(CaseReferenceGenerator.generate())
                .title(r.title()).summary(r.summary())
                .caseTypeId(r.caseTypeId()).departmentId(r.departmentId()).businessUnitId(r.businessUnitId())
                .categoryId(r.categoryId()).categorySource(r.categoryId() == null ? null : "Manual")
                .businessJustification(r.businessJustification())
                .estimatedCost(r.estimatedCost()).expectedBenefit(r.expectedBenefit())
                .riskAssessment(r.riskAssessment())
                .requestorUserId(SecurityUtil.currentUserId())
                .currentOwnerUserId(SecurityUtil.currentUserId())
                .statusCode("DRAFT").versionNumber(1)
                .priorityLevel("NORMAL").escalationLevel(0).reworkCount(0)
                .contentHash(sha256(r.title().toLowerCase().trim() + "|" + r.summary().toLowerCase().trim()))
                .build();
        repo.save(c);
        historyRepo.save(CaseHistory.builder().caseId(c.getCaseId())
                .actionType("CREATED").actorUserId(c.getRequestorUserId())
                .fromStatus(null).toStatus("DRAFT").comment("Case created").actionOn(java.time.LocalDateTime.now()).build());
        auditService.log("CREATE", "BusinessCase", c.getCaseId(), "Draft created");
        return toResponse(c);
    }

    @Transactional
    public CaseResponse update(String id, CaseUpdateRequest r) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        if (!c.getRequestorUserId().equals(SecurityUtil.currentUserId()))
            throw new BusinessRuleException("Only the requestor can edit this case");
        if (!"DRAFT".equals(c.getStatusCode())
                && !"REWORK_REQUIRED".equals(c.getStatusCode())
                && !"CLARIFICATION_REQUIRED".equals(c.getStatusCode())
                && !"MORE_INFO_REQUIRED".equals(c.getStatusCode()))
            throw new BusinessRuleException("Case cannot be edited in status " + c.getStatusCode());

        boolean keyChange = false;
        if (r.title() != null && !r.title().equals(c.getTitle())) { c.setTitle(r.title()); keyChange = true; }
        if (r.summary() != null && !r.summary().equals(c.getSummary())) { c.setSummary(r.summary()); keyChange = true; }
        if (r.caseTypeId() != null && !r.caseTypeId().equals(c.getCaseTypeId())) { c.setCaseTypeId(r.caseTypeId()); keyChange = true; }
        if (r.departmentId() != null) c.setDepartmentId(r.departmentId());
        if (r.businessUnitId() != null) c.setBusinessUnitId(r.businessUnitId());
        if (r.categoryId() != null) { c.setCategoryId(r.categoryId()); c.setCategorySource("Manual"); }
        if (r.businessJustification() != null) c.setBusinessJustification(r.businessJustification());
        if (r.estimatedCost() != null) {
            if (c.getEstimatedCost() == null || r.estimatedCost().compareTo(c.getEstimatedCost()) != 0) keyChange = true;
            c.setEstimatedCost(r.estimatedCost());
        }
        if (r.expectedBenefit() != null) c.setExpectedBenefit(r.expectedBenefit());
        if (r.riskAssessment() != null) c.setRiskAssessment(r.riskAssessment());
        c.setContentHash(sha256(c.getTitle().toLowerCase().trim() + "|" + c.getSummary().toLowerCase().trim()));

        // If key data changed and the case was in REWORK/CLARIFICATION, on resubmit we should restart workflow.
        // We mark this implicitly — submit() will resolve a fresh workflow.
        if (keyChange) auditService.log("EDIT_KEY_FIELDS", "BusinessCase", c.getCaseId(), "Key data changed");
        return toResponse(c);
    }

    @Transactional
    public CaseResponse submit(String id) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        if (!c.getRequestorUserId().equals(SecurityUtil.currentUserId()))
            throw new BusinessRuleException("Only the requestor can submit this case");
        engine.submit(c);
        return toResponse(c);
    }

    @Transactional
    public CaseResponse performAction(String id, String action, String comment) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        engine.performAction(c, action, comment);
        return toResponse(c);
    }

    @Transactional
    public CaseResponse reassign(String id, String toUserId, String reason) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        engine.reassign(c, toUserId, reason);
        return toResponse(c);
    }

    @Transactional
    public CaseResponse cancel(String id, String reason) {
        BusinessCase c = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Case", id));
        engine.cancel(c, reason);
        return toResponse(c);
    }

    @Transactional
    public CommentDto addComment(String caseId, CommentRequest req) {
        repo.findById(caseId).orElseThrow(() -> new ResourceNotFoundException("Case", caseId));
        CaseComment cm = commentRepo.save(CaseComment.builder()
                .caseId(caseId).authorUserId(SecurityUtil.currentUserId())
                .commentText(req.text()).commentType(req.type() == null ? "GENERAL" : req.type()).build());
        historyRepo.save(CaseHistory.builder().caseId(caseId).actionType("COMMENT")
                .actorUserId(SecurityUtil.currentUserId()).comment(req.text())
                .actionOn(java.time.LocalDateTime.now()).build());
        return toComment(cm);
    }

    /* --------------------------------- Mappers --------------------------------- */

    private CaseListItem toListItem(BusinessCase c) {
        String ctype = caseTypeRepo.findById(c.getCaseTypeId()).map(t -> t.getTypeName()).orElse("");
        String dept = deptRepo.findById(c.getDepartmentId()).map(d -> d.getDepartmentName()).orElse("");
        String reqName = userRepo.findById(c.getRequestorUserId()).map(u -> u.getFullName()).orElse("");
        return new CaseListItem(c.getCaseId(), c.getCaseReferenceNo(), c.getTitle(), c.getStatusCode(),
                ctype, dept, reqName, c.getEstimatedCost(), c.getSubmittedOn(), c.getSlaDueOn(),
                slaService.evaluateState(c), c.getPriorityLevel(), c.getEscalationLevel());
    }

    public CaseResponse toResponse(BusinessCase c) {
        CaseResponse.NamedRef ctype = caseTypeRepo.findById(c.getCaseTypeId())
                .map(t -> new CaseResponse.NamedRef(t.getCaseTypeId(), t.getTypeName())).orElse(null);
        CaseResponse.NamedRef dept = deptRepo.findById(c.getDepartmentId())
                .map(d -> new CaseResponse.NamedRef(d.getDepartmentId(), d.getDepartmentName())).orElse(null);
        CaseResponse.NamedRef bu = buRepo.findById(c.getBusinessUnitId())
                .map(b -> new CaseResponse.NamedRef(b.getBusinessUnitId(), b.getBusinessUnitName())).orElse(null);
        CaseResponse.NamedRef cat = c.getCategoryId() == null ? null : categoryRepo.findById(c.getCategoryId())
                .map(x -> new CaseResponse.NamedRef(x.getCategoryId(), x.getCategoryName())).orElse(null);
        CaseResponse.NamedRef req = userRepo.findById(c.getRequestorUserId())
                .map(u -> new CaseResponse.NamedRef(u.getUserId(), u.getFullName())).orElse(null);
        CaseResponse.NamedRef owner = c.getCurrentOwnerUserId() == null ? null
                : userRepo.findById(c.getCurrentOwnerUserId())
                    .map(u -> new CaseResponse.NamedRef(u.getUserId(), u.getFullName())).orElse(null);

        List<CaseResponse.AttachmentDto> atts = attRepo.findByCaseId(c.getCaseId()).stream()
                .map(a -> new CaseResponse.AttachmentDto(a.getAttachmentId(), a.getFileName(), a.getFileSize(), a.getContentType())).toList();
        List<CaseResponse.AssignmentDto> assigns = assignmentRepo.findByCaseId(c.getCaseId()).stream()
                .map(this::toAssignment).collect(Collectors.toList());

        List<CaseResponse.WorkflowStepDto> steps = List.of();
        if (c.getWorkflowId() != null) {
            steps = stepRepo.findByWorkflowIdOrderBySequenceNoAsc(c.getWorkflowId()).stream()
                    .map(s -> new CaseResponse.WorkflowStepDto(s.getStepId(), s.getStepName(),
                            s.getSequenceNo(), s.getApprovalType(),
                            s.getStepId().equals(c.getCurrentStepId())))
                    .toList();
        }

        return new CaseResponse(c.getCaseId(), c.getCaseReferenceNo(), c.getTitle(), c.getSummary(),
                ctype, dept, bu, cat, c.getCategorySource(), c.getAiConfidenceScore(),
                c.getBusinessJustification(), c.getEstimatedCost(), c.getExpectedBenefit(), c.getRiskAssessment(),
                req, owner, c.getStatusCode(), c.getWorkflowId(), c.getCurrentStepId(),
                c.getSubmittedOn(), c.getClosedOn(), c.getSlaDueOn(), slaService.evaluateState(c),
                c.getPriorityLevel(), c.getEscalationLevel(), c.getReworkCount(),
                c.getVersionNumber(), c.getCreatedOn(), c.getUpdatedOn(), atts, assigns, steps);
    }

    private CaseResponse.AssignmentDto toAssignment(CaseAssignment a) {
        CaseResponse.NamedRef u = userRepo.findById(a.getAssignedUserId())
                .map(x -> new CaseResponse.NamedRef(x.getUserId(), x.getFullName())).orElse(null);
        return new CaseResponse.AssignmentDto(a.getAssignmentId(), u, a.getStepId(), a.getAssignedRole(),
                a.getDecision() == null ? a.getStatus() : a.getDecision(), a.getDecisionOn());
    }

    private CaseTimelineEntry toEntry(CaseHistory h) {
        String name = userRepo.findById(h.getActorUserId()).map(u -> u.getFullName()).orElse(h.getActorUserId());
        return new CaseTimelineEntry(h.getHistoryId(), h.getActionType(), name, h.getComment(),
                h.getFromStatus(), h.getToStatus(), h.getActionOn());
    }

    private CommentDto toComment(CaseComment cm) {
        String name = userRepo.findById(cm.getAuthorUserId()).map(u -> u.getFullName()).orElse(cm.getAuthorUserId());
        return new CommentDto(cm.getCommentId(), cm.getCaseId(), cm.getAuthorUserId(), name,
                cm.getCommentText(), cm.getCommentType(), cm.getCreatedOn());
    }

    /* --------------------------------- Internals --------------------------------- */

    private void validateRefs(String typeId, String deptId, String buId, String categoryId) {
        Optional.of(typeId).filter(caseTypeRepo::existsById).orElseThrow(() -> new BusinessRuleException("Invalid caseTypeId"));
        Optional.of(deptId).filter(deptRepo::existsById).orElseThrow(() -> new BusinessRuleException("Invalid departmentId"));
        Optional.of(buId).filter(buRepo::existsById).orElseThrow(() -> new BusinessRuleException("Invalid businessUnitId"));
        if (categoryId != null && !categoryRepo.existsById(categoryId))
            throw new BusinessRuleException("Invalid categoryId");
    }

    private String sha256(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return ""; }
    }
}
