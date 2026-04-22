package com.bcms.modules.cases.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CaseResponse(
    String caseId,
    String caseReferenceNo,
    String title,
    String summary,
    NamedRef caseType,
    NamedRef department,
    NamedRef businessUnit,
    NamedRef category,
    String categorySource,
    Integer aiConfidenceScore,
    String businessJustification,
    BigDecimal estimatedCost,
    String expectedBenefit,
    String riskAssessment,
    NamedRef requestor,
    NamedRef currentOwner,
    String status,
    String workflowId,
    String currentStepId,
    LocalDateTime submittedOn,
    LocalDateTime closedOn,
    LocalDateTime slaDueOn,
    String slaState,        // ON_TRACK, AT_RISK, BREACHED
    String priorityLevel,   // LOW, NORMAL, HIGH, URGENT
    int escalationLevel,
    int reworkCount,
    int versionNumber,
    LocalDateTime createdOn,
    LocalDateTime updatedOn,
    List<AttachmentDto> attachments,
    List<AssignmentDto> assignments,
    List<WorkflowStepDto> workflowSteps
) {
    public record NamedRef(String id, String name) {}
    public record AttachmentDto(String attachmentId, String fileName, long fileSize, String contentType) {}
    public record AssignmentDto(String assignmentId, NamedRef user, String stepId, String role,
                                String decision, LocalDateTime decisionOn) {}
    public record WorkflowStepDto(String stepId, String stepName, int sequenceNo, String approvalType, boolean isCurrent) {}
}
