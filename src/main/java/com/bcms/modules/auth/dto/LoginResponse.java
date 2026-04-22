package com.bcms.modules.auth.dto;

import com.bcms.modules.user.dto.UserDto;

public record LoginResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserDto user) {}
