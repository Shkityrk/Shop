package com.shop.auth.domain;

/**
 * Доменная модель пользователя — эквивалент dataclass User
 * (auth/src/domain/models/user.py).
 */
public record User(
        Long id,
        String firstName,
        String lastName,
        String username,
        String email,
        String hashedPassword,
        String userRole
) {
}
