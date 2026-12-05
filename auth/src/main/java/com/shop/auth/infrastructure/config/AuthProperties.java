package com.shop.auth.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Параметры JWT — из тех же env-переменных, что и в Python-версии:
 * AUTH_SECRET_KEY / AUTH_ACCESS_TOKEN_EXPIRE_MINUTES (auth/src/config/config.py).
 * Алгоритм фиксирован HS256 (контракт дизайн-дока), AUTH_ALGORITHM не читается.
 */
@ConfigurationProperties(prefix = "auth")
public record AuthProperties(
        String secretKey,
        int accessTokenExpireMinutes
) {
}
