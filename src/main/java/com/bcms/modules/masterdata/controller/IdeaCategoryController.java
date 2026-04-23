package com.bcms.modules.masterdata.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.modules.masterdata.dto.IdeaCategoryRequest;
import com.bcms.modules.masterdata.dto.IdeaCategoryResponse;
import com.bcms.modules.masterdata.dto.MasterDataUpdateRequest;
import com.bcms.modules.masterdata.service.IdeaCategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master-data/categories")
@RequiredArgsConstructor
public class IdeaCategoryController {

    private final IdeaCategoryService categoryService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<IdeaCategoryResponse>>> getActiveCategories() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getActiveCategories()));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<IdeaCategoryResponse>>> getAllCategories() {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getAllCategories()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<IdeaCategoryResponse>> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(categoryService.getCategoryById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<IdeaCategoryResponse>> createCategory(
            @Valid @RequestBody IdeaCategoryRequest request) {
        IdeaCategoryResponse created = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Category created successfully", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<IdeaCategoryResponse>> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody MasterDataUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Category updated successfully",
                categoryService.updateCategory(id, request)));
    }
}
