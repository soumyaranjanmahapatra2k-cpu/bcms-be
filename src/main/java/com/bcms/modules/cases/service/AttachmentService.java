package com.bcms.modules.cases.service;

import com.bcms.common.exception.BusinessRuleException;
import com.bcms.common.exception.ResourceNotFoundException;
import com.bcms.modules.audit.service.AuditService;
import com.bcms.modules.cases.entity.CaseAttachment;
import com.bcms.modules.cases.repository.BusinessCaseRepository;
import com.bcms.modules.cases.repository.CaseAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final CaseAttachmentRepository attRepo;
    private final BusinessCaseRepository caseRepo;
    private final AuditService auditService;

    @Value("${bcms.upload.dir:./data/uploads}") private String uploadDir;
    @Value("${bcms.upload.max-size-mb:25}") private long maxMb;

    private static final Set<String> ALLOWED = Set.of(
            "application/pdf", "image/png", "image/jpeg", "image/jpg",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/plain", "text/csv");

    @Transactional
    public CaseAttachment upload(String caseId, MultipartFile file) throws IOException {
        if (caseRepo.findById(caseId).isEmpty()) throw new ResourceNotFoundException("Case", caseId);
        if (file.isEmpty()) throw new BusinessRuleException("Empty file");
        if (file.getSize() > maxMb * 1024 * 1024) throw new BusinessRuleException("File exceeds " + maxMb + "MB");
        String ct = file.getContentType() == null ? "application/octet-stream" : file.getContentType();
        if (!ALLOWED.contains(ct)) throw new BusinessRuleException("Unsupported content type: " + ct);

        Path base = Paths.get(uploadDir, caseId);
        Files.createDirectories(base);
        String stored = UUID.randomUUID() + "_" + sanitize(file.getOriginalFilename());
        Path target = base.resolve(stored);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        CaseAttachment a = attRepo.save(CaseAttachment.builder()
                .caseId(caseId).fileName(file.getOriginalFilename())
                .filePath(target.toString()).fileSize(file.getSize())
                .contentType(ct).build());
        auditService.log("ATTACH_UPLOAD", "BusinessCase", caseId, file.getOriginalFilename());
        return a;
    }

    @Transactional(readOnly = true)
    public List<CaseAttachment> list(String caseId) { return attRepo.findByCaseId(caseId); }

    @Transactional(readOnly = true)
    public byte[] download(String attachmentId) throws IOException {
        CaseAttachment a = attRepo.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment", attachmentId));
        return Files.readAllBytes(Paths.get(a.getFilePath()));
    }

    @Transactional(readOnly = true)
    public CaseAttachment metadata(String id) {
        return attRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attachment", id));
    }

    @Transactional
    public void delete(String id) {
        CaseAttachment a = attRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Attachment", id));
        try { Files.deleteIfExists(Paths.get(a.getFilePath())); } catch (IOException ignore) {}
        attRepo.delete(a);
        auditService.log("ATTACH_DELETE", "BusinessCase", a.getCaseId(), a.getFileName());
    }

    private String sanitize(String n) { return n == null ? "file" : n.replaceAll("[^a-zA-Z0-9._-]", "_"); }
}
