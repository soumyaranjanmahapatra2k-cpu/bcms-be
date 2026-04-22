package com.bcms.modules.cases.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.cases.entity.CaseAttachment;
import com.bcms.modules.cases.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/cases/{caseId}/attachments")
@RequiredArgsConstructor
public class AttachmentController {

    private final AttachmentService service;

    @PostMapping
    public ApiResponse<Map<String, String>> upload(@PathVariable String caseId,
                                                   @RequestParam("file") MultipartFile file) throws IOException {
        CaseAttachment a = service.upload(caseId, file);
        return ApiResponse.ok("Uploaded", Map.of("attachmentId", a.getAttachmentId(), "fileName", a.getFileName()));
    }

    @GetMapping
    public ApiResponse<List<CaseAttachment>> list(@PathVariable String caseId) {
        return ApiResponse.ok(service.list(caseId));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<ByteArrayResource> download(@PathVariable String caseId, @PathVariable String id) throws IOException {
        CaseAttachment a = service.metadata(id);
        byte[] data = service.download(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + a.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(a.getContentType() == null ? "application/octet-stream" : a.getContentType()))
                .contentLength(data.length)
                .body(new ByteArrayResource(data));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String caseId, @PathVariable String id) {
        service.delete(id);
        return ApiResponse.ok("Deleted", null);
    }
}
