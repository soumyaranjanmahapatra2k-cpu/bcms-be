package com.bcms.modules.user.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.dto.PageResponse;
import com.bcms.modules.user.dto.UserCreateRequest;
import com.bcms.modules.user.dto.UserDto;
import com.bcms.modules.user.dto.UserUpdateRequest;
import com.bcms.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGEMENT')")
    public ApiResponse<PageResponse<UserDto>> list(@RequestParam(required = false) String q,
                                                   @RequestParam(required = false) String status,
                                                   @RequestParam(defaultValue = "0") int page,
                                                   @RequestParam(defaultValue = "50") int size) {
        var p = userService.search(q, status, PageRequest.of(page, size, Sort.by("fullName").ascending()));
        return ApiResponse.ok(PageResponse.of(p));
    }

    @GetMapping("/{id}")
    public ApiResponse<UserDto> get(@PathVariable String id) {
        return ApiResponse.ok(userService.get(id));
    }

    @GetMapping("/by-role/{role}")
    public ApiResponse<java.util.List<UserDto>> byRole(@PathVariable String role) {
        return ApiResponse.ok(userService.findByRole(role));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> create(@Valid @RequestBody UserCreateRequest req) {
        return ApiResponse.ok("Created", userService.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> update(@PathVariable String id, @Valid @RequestBody UserUpdateRequest req) {
        return ApiResponse.ok("Updated", userService.update(id, req));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<UserDto> toggleStatus(@PathVariable String id, @RequestBody Map<String, String> body) {
        return ApiResponse.ok("Updated", userService.toggleStatus(id, body.get("status")));
    }
}
