package com.shop.auth.infrastructure.persistence;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Репозиторий users. Заменяет прежний HTTP-клиент к Data Service
 * (auth/src/infrastructure/http/user_repository_http.py) — Java-auth пишет
 * в таблицу users напрямую.
 */
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    @Query("""
            select count(e) > 0 from UserEntity e
            where e.username = :username or e.email = :email
            """)
    boolean existsByUsernameOrEmail(@Param("username") String username, @Param("email") String email);
}
