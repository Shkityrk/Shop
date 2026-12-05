-- Таблица users: DDL соответствует Python-модели UserORM (auth/src/infrastructure/db/models/user_model.py)
-- и репозиторию Go-сервиса data (data/internal/infrastructure/repository/user_repository_impl.go).
-- Имена колонок snake_case: id, first_name, last_name, username, email, hashed_password, user_role.

CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    first_name      VARCHAR,
    last_name       VARCHAR,
    username        VARCHAR UNIQUE NOT NULL,
    email           VARCHAR UNIQUE NOT NULL,
    hashed_password VARCHAR NOT NULL,
    user_role       VARCHAR NOT NULL DEFAULT 'client'
);
