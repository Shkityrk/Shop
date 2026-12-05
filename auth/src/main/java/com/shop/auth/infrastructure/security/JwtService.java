package com.shop.auth.infrastructure.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import com.shop.auth.error.UnauthorizedException;
import com.shop.auth.infrastructure.config.AuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.stereotype.Component;

/**
 * JWT HS256 (jjwt) — совместимо с токенами python-jose: claims sub = username,
 * role, exp. Секрет AUTH_SECRET_KEY, TTL AUTH_ACCESS_TOKEN_EXPIRE_MINUTES
 * (перенесено из auth_service.py: create_access_token / get_current_user).
 */
@Component
public class JwtService {

    private final SecretKey key;
    private final int expireMinutes;

    public JwtService(AuthProperties properties) {
        this.key = new SecretKeySpec(properties.secretKey().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        this.expireMinutes = properties.accessTokenExpireMinutes();
    }

    /** Эквивалент AuthService.create_access_token: to_encode = {sub, role, exp}. */
    public String createAccessToken(String username, String role) {
        Instant expiry = Instant.now().plus(java.time.Duration.ofMinutes(expireMinutes));
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .expiration(Date.from(expiry))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** Эквивалент AuthService.get_current_user (этап декодирования): неверный/просроченный токен -> 401. */
    public Claims decode(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (RuntimeException e) {
            throw new UnauthorizedException("Не удалось проверить учетные данные");
        }
    }
}
