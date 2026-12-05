package com.shop.cart.error;

/** HTTP 400 — заголовок X-User-Id не число (аналог HTTPException(400, ...) в Python). */
public class InvalidUserIdFormatException extends RuntimeException {

    public InvalidUserIdFormatException(String message) {
        super(message);
    }
}
