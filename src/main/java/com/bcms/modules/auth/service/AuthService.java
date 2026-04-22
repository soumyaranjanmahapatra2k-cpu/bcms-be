package com.bcms.modules.auth.service;

import com.bcms.common.exception.UnauthorizedException;
import com.bcms.modules.auth.dto.LoginRequest;
import com.bcms.modules.auth.dto.LoginResponse;
import com.bcms.modules.auth.dto.RefreshTokenRequest;
import com.bcms.modules.user.service.UserService;
import com.bcms.security.CustomUserDetailsService;
import com.bcms.security.JwtTokenProvider;
import com.bcms.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwt;
    private final CustomUserDetailsService uds;
    private final UserService userService;

    public LoginResponse login(LoginRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        UserPrincipal up = (UserPrincipal) auth.getPrincipal();
        String access = jwt.generateAccessToken(up);
        String refresh = jwt.generateRefreshToken(up);
        return new LoginResponse(access, refresh, "Bearer", jwt.getAccessTtlSeconds(), userService.get(up.getId()));
    }

    public LoginResponse refresh(RefreshTokenRequest req) {
        if (!jwt.validate(req.refreshToken())) throw new UnauthorizedException("Invalid refresh token");
        String userId = jwt.getUserId(req.refreshToken());
        UserPrincipal up = uds.loadById(userId);
        String access = jwt.generateAccessToken(up);
        String refresh = jwt.generateRefreshToken(up);
        return new LoginResponse(access, refresh, "Bearer", jwt.getAccessTtlSeconds(), userService.get(up.getId()));
    }
}
