package com.shop.cart.presentation;

import java.util.Optional;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import com.shop.cart.error.InvalidUserIdFormatException;
import com.shop.cart.error.UnauthorizedException;

/**
 * Аналог dependences.get_user_id (cart/src/presentation/routers/dependences.py):
 * читает заголовок X-User-Id, статус и текст ошибки — дословно из Python:
 * нет заголовка -> 401 «User ID not found in headers. Authentication required.»,
 * не число -> 400 «Invalid user ID format».
 */
public class UserIdArgumentResolver implements HandlerMethodArgumentResolver {

    public static final String USER_ID_HEADER = "X-User-Id";

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(CurrentUserId.class)
                && Integer.class.equals(parameter.getParameterType());
    }

    @Override
    public Object resolveArgument(MethodParameter parameter,
                                  ModelAndViewContainer mavContainer,
                                  NativeWebRequest webRequest,
                                  WebDataBinderFactory binderFactory) {
        String header = webRequest.getHeader(USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            throw new UnauthorizedException("User ID not found in headers. Authentication required.");
        }
        try {
            return Integer.valueOf(header.trim());
        } catch (NumberFormatException ex) {
            throw new InvalidUserIdFormatException("Invalid user ID format");
        }
    }
}
