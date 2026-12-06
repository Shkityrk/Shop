package com.shop.auth.presentation;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;

/**
 * Cookie access_token — репликация set_cookie/delete_cookie из Python:
 * значение "Bearer <jwt>" (пробел внутри значения — контракт gateway,
 * RFC 6265-процессор Tomcat его отвергает, поэтому заголовок формируется вручную),
 * httponly, session-cookie (без Max-Age), path=/.
 */
public final class CookieHelper {

    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String BEARER_PREFIX = "Bearer ";

    private CookieHelper() {
    }

    public static void setAccessToken(HttpServletResponse response, String jwt) {
        response.addHeader(HttpHeaders.SET_COOKIE,
                ACCESS_TOKEN_COOKIE + "=" + BEARER_PREFIX + jwt + "; Path=/; HttpOnly");
    }

    /** Эквивалент response.delete_cookie(key="access_token") — те же атрибуты + Max-Age=0. */
    public static void deleteAccessToken(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE,
                ACCESS_TOKEN_COOKIE + "=; Path=/; HttpOnly; Max-Age=0");
    }
}
