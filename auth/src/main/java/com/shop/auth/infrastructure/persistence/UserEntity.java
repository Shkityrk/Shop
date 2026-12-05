package com.shop.auth.infrastructure.persistence;

import com.shop.auth.domain.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA-сущность на таблицу users — имена колонок дословно из UserORM
 * (auth/src/infrastructure/db/models/user_model.py) и репозитория Go data
 * (data/internal/infrastructure/repository/user_repository_impl.go):
 * id, first_name, last_name, username, email, hashed_password, user_role.
 */
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;

    private String lastName;

    private String username;

    private String email;

    private String hashedPassword;

    @Column(nullable = false)
    private String userRole;

    protected UserEntity() {
    }

    public UserEntity(String firstName, String lastName, String username, String email,
                      String hashedPassword, String userRole) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.userRole = userRole;
    }

    public static UserEntity from(User user) {
        return new UserEntity(user.firstName(), user.lastName(), user.username(), user.email(),
                user.hashedPassword(), user.userRole());
    }

    public User toDomain() {
        return new User(id, firstName, lastName, username, email, hashedPassword, userRole);
    }
}
