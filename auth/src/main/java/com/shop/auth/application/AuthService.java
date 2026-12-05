package com.shop.auth.application;

import java.util.Optional;

import com.shop.auth.domain.User;
import com.shop.auth.error.BadRequestException;
import com.shop.auth.error.UnauthorizedException;
import com.shop.auth.infrastructure.persistence.UserEntity;
import com.shop.auth.infrastructure.persistence.UserRepository;
import com.shop.auth.infrastructure.security.JwtService;
import com.shop.auth.presentation.dto.UserCreateRequest;
import com.shop.auth.presentation.dto.UserLoginRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Бизнес-логика auth — перенос auth_service.py
 * (auth/src/application/services/auth_service.py).
 */
@Service
public class AuthService {

    private static final String DEFAULT_ROLE = "client";
    private static final String ADMIN_ROLE = "admin";

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, JwtService jwtService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Регистрация. Правило ролей (фикс бага эскалации привилегий):
     * user_role из тела принимается ТОЛЬКО если запрос несёт валидный JWT
     * (cookie или Authorization) с role=admin, иначе создаётся client.
     */
    @Transactional
    public User register(UserCreateRequest request, String token) {
        if (userRepository.existsByUsernameOrEmail(request.username(), request.email())) {
            throw new BadRequestException("Пользователь с таким именем или email уже существует");
        }

        String requestedRole = request.user_role();
        String role = DEFAULT_ROLE;
        if (requestedRole != null && !DEFAULT_ROLE.equals(requestedRole)) {
            if (isAdminToken(token)) {
                role = requestedRole;
            }
        }

        UserEntity saved = userRepository.save(UserEntity.from(new User(
                null,
                request.first_name(),
                request.last_name(),
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                role)));
        return saved.toDomain();
    }

    /** Эквивалент authenticate_user: пустой Optional при неверных кредах. */
    public Optional<User> authenticate(UserLoginRequest login) {
        return userRepository.findByUsername(login.username())
                .map(UserEntity::toDomain)
                .filter(user -> passwordEncoder.matches(login.password(), user.hashedPassword()));
    }

    /** Эквивалент create_access_token. */
    public String createAccessToken(String username, String role) {
        return jwtService.createAccessToken(username, role);
    }

    /** Эквивалент get_current_user: декодирование токена + поиск пользователя по sub. */
    public User getCurrentUser(String token) {
        String username = jwtService.decode(token).getSubject();
        if (username == null) {
            throw new UnauthorizedException("Не удалось проверить учетные данные");
        }
        return userRepository.findByUsername(username)
                .map(UserEntity::toDomain)
                .orElseThrow(() -> new UnauthorizedException("Не удалось проверить учетные данные"));
    }

    /** Токен не предъявлен или невалиден -> не админ (создаётся client, без исключения). */
    private boolean isAdminToken(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }
        try {
            return ADMIN_ROLE.equals(jwtService.decode(token).get("role"));
        } catch (UnauthorizedException e) {
            return false;
        }
    }
}
