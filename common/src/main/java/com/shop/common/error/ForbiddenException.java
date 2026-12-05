package com.shop.common.error;

/** Доступ запрещён — маппится в HTTP 403 с сообщением в поле {@code detail}. */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
