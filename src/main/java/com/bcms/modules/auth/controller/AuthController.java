package com.bcms.modules.auth.controller;

import com.bcms.common.dto.ApiResponse;
import com.bcms.common.util.SecurityUtil;
import com.bcms.modules.auth.dto.LoginRequest;
import com.bcms.modules.auth.dto.LoginResponse;
import com.bcms.modules.auth.dto.RefreshTokenRequest;
import com.bcms.modules.auth.service.AuthService;
import com.bcms.modules.user.dto.UserDto;
import com.bcms.modules.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        return ApiResponse.ok("Login successful", authService.login(req));
    }

    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest req) {
        return ApiResponse.ok("Token refreshed", authService.refresh(req));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        // Stateless JWT — client discards token
        return ApiResponse.ok("Logged out", null);
    }

    @GetMapping("/me")
    public ApiResponse<UserDto> me() {
        return ApiResponse.ok(userService.get(SecurityUtil.currentUserId()));
    }
}
