-- Таблица product: DDL по заданию, сверено с Python-моделью ProductORM
-- (product/src/infrastructure/db/models/product.py, storage_rule_id был
-- Integer NULL; BIGINT NULL — часть багфикса storage_rule_id).
-- Имена колонок snake_case: id, name, short_description, full_description,
-- composition, weight, price, photo, storage_rule_id.

CREATE TABLE product (
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR UNIQUE NOT NULL,
    short_description TEXT,
    full_description  TEXT,
    composition       TEXT,
    weight            FLOAT8,
    price             DECIMAL(10, 2),
    photo             TEXT,
    storage_rule_id   BIGINT
);
