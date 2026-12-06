package com.shop.auth.presentation;

import com.shop.auth.application.AuthService;
import com.shop.auth.domain.User;
import com.shop.auth.error.UnauthorizedException;
import com.shop.auth.presentation.dto.AuthResponse;
import com.shop.auth.presentation.dto.MessageResponse;
import com.shop.auth.presentation.dto.UserCreateRequest;
import com.shop.auth.presentation.dto.UserLoginRequest;
import com.shop.auth.presentation.dto.UserResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Роутеры auth — перенос register.py, login.py, logout.py, info.py,
 * protected_route.py (все под /auth).
 */
@RestController
public class AuthController {

    private static final String WRONG_CREDENTIALS = "Неверное имя пользователя или пароль";
    private static final String NO_TOKEN = "Не удалось проверить токен";
    private static final String BEARER_PREFIX = "Bearer ";

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** POST /auth/register — форма ответа дословно из register.py. */
    @PostMapping("/auth/register")
    public AuthResponse register(@Valid @RequestBody UserCreateRequest request,
                                 HttpServletRequest httpRequest,
                                 HttpServletResponse httpResponse) {
        String token = extractToken(httpRequest);
        User user = authService.register(request, token);
        String accessToken = authService.createAccessToken(user.username(), user.userRole());
        CookieHelper.setAccessToken(httpResponse, accessToken);
        return new AuthResponse(
                "Успешная регистрация",
                toUserResponse(user));
    }

    /** POST /auth/login — форма ответа дословно из login.py. */
    @PostMapping("/auth/login")
    public AuthResponse login(@Valid @RequestBody UserLoginRequest request,
                              HttpServletResponse httpResponse) {
        User user = authService.authenticate(request).orElse(null);
        if (user == null) {
            throw new UnauthorizedException(WRONG_CREDENTIALS);
        }
        String accessToken = authService.createAccessToken(user.username(), user.userRole());
        CookieHelper.setAccessToken(httpResponse, accessToken);
        return new AuthResponse(
                "Успешный вход",
                toUserResponse(user));
    }

    /** POST /auth/logout — удаляет cookie теми же атрибутами, без валидации токена. */
    @PostMapping("/auth/logout")
    public MessageResponse logout(HttpServletResponse httpResponse) {
        CookieHelper.deleteAccessToken(httpResponse);
        return new MessageResponse("Успешный выход");
    }

    /** GET /auth/info — токен из cookie/Authorization, ответ UserOut. */
    @GetMapping("/auth/info")
    public UserResponse info(HttpServletRequest httpRequest) {
        User user = authService.getCurrentUser(requireToken(httpRequest));
        return toUserResponse(user);
    }

    /** GET /auth/protected-route — {"message": "Привет, <username>!"}. */
    @GetMapping("/auth/protected-route")
    public MessageResponse protectedRoute(HttpServletRequest httpRequest) {
        User user = authService.getCurrentUser(requireToken(httpRequest));
        return new MessageResponse("Привет, " + user.username() + "!");
    }

    private UserResponse toUserResponse(User user) {
        return new UserResponse(user.id(), user.firstName(), user.lastName(),
                user.username(), user.email(), user.userRole());
    }

    /**
     * Токен обязателен: cookie access_token (срез префикса "Bearer ") или
     * Authorization: Bearer <jwt>; нет cookie и заголовка -> 401
     * "Не удалось проверить токен" (get_token_from_cookie из auth_service.py).
     */
    private String requireToken(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            throw new UnauthorizedException(NO_TOKEN);
        }
        return token;
    }

    private String extractToken(HttpServletRequest request) {
        // Gateway оборачивает значение cookie в кавычки (Go http.AddCookie),
        // а Tomcat отклоняет такие значения при чтении (пробел внутри) — поэтому
        // парсим сырой заголовок lenient-но, как это делал starlette (SimpleCookie).
        String header = request.getHeader("Cookie");
        if (header != null) {
            for (String part : header.split(";")) {
                String pair = part.trim();
                int eq = pair.indexOf('=');
                if (eq > 0 && CookieHelper.ACCESS_TOKEN_COOKIE.equals(pair.substring(0, eq))) {
                    String value = trimQuotes(pair.substring(eq + 1));
                    if (value.startsWith(BEARER_PREFIX)) {
                        return value.substring(BEARER_PREFIX.length());
                    }
                    return value;
                }
            }
        }
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith(BEARER_PREFIX)) {
            return authorization.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    private static String trimQuotes(String value) {
        if (value != null && value.length() >= 2 && value.charAt(0) == '"' && value.charAt(value.length() - 1) == '"') {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
