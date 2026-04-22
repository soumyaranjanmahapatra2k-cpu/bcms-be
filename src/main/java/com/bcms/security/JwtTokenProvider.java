package com.bcms.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long jwtExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenProvider(@Value("${bcms.security.jwt-secret}") String secret,
                            @Value("${bcms.security.jwt-expiration-ms}") long jwtExpirationMs,
                            @Value("${bcms.security.refresh-expiration-ms}") long refreshExpirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.jwtExpirationMs = jwtExpirationMs;
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateAccessToken(UserPrincipal user) {
        return build(user, jwtExpirationMs, "access");
    }

    public String generateRefreshToken(UserPrincipal user) {
        return build(user, refreshExpirationMs, "refresh");
    }

    private String build(UserPrincipal user, long ttl, String type) {
        Date now = new Date();
        return Jwts.builder()
                .subject(user.getId())
                .claim("email", user.getEmail())
                .claim("name", user.getFullName())
                .claim("roles", user.getRoles())
                .claim("type", type)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + ttl))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public boolean validate(String token) {
        try { parse(token); return true; }
        catch (Exception ex) { log.debug("JWT validation failed: {}", ex.getMessage()); return false; }
    }

    public String getUserId(String token) { return parse(token).getSubject(); }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        Object r = parse(token).get("roles");
        return r instanceof List<?> list ? (List<String>) list : List.of();
    }

    public long getAccessTtlSeconds() { return jwtExpirationMs / 1000; }
}
