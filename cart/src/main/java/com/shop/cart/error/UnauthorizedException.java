package com.shop.cart.error;

/** HTTP 401 — нет заголовка X-User-Id (аналог HTTPException(401, ...) в Python). */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
