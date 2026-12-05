package com.shop.auth.presentation;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cookie access_token — репликация set_cookie/delete_cookie из Python:
 * значение "Bearer <jwt>", httponly, session-cookie (без Max-Age), path=/.
 */
public final class CookieHelper {

    public static final String ACCESS_TOKEN_COOKIE = "access_token";
    private static final String BEARER_PREFIX = "Bearer ";

    private CookieHelper() {
    }

    public static void setAccessToken(HttpServletResponse response, String jwt) {
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE, BEARER_PREFIX + jwt);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        response.addCookie(cookie);
    }

    /** Эквивалент response.delete_cookie(key="access_token") — те же атрибуты. */
    public static void deleteAccessToken(HttpServletResponse response) {
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);
    }
}
