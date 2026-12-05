-- DDL пяти таблиц warehouse — сверено с Python-моделями db/models
-- (warehouse/src/infrastructure/db/models/{warehouse,storage_rule,location,inventory}.py).
-- Имена колонок snake_case, имена таблиц дословно: warehouses, storage_rules,
-- bin_locations, inventory_items, inventory_movements.
--
-- Типы: id — BIGSERIAL (конвенция проекта, как в auth/product V1__init.sql);
-- temps FLOAT8; quantity/product_id — целые; product_id — без FK
-- (logical reference на таблицу product сервиса product).
--
-- FK-правила как в Python-моделях: bin_locations.warehouse_id и
-- inventory_items.warehouse_id/bin_id — ON DELETE CASCADE;
-- bin_locations.storage_rule_id и все FK inventory_movements — nullable
-- без каскада (удаление склада/ячейки с историей движений упадёт с
-- FK-нарушением, как и в Python).

CREATE TABLE warehouses (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR UNIQUE NOT NULL,
    address       TEXT NOT NULL,
    working_hours VARCHAR
);

CREATE TABLE storage_rules (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR UNIQUE NOT NULL,
    description   VARCHAR,
    is_hazardous  BOOLEAN NOT NULL DEFAULT FALSE,
    is_oversized  BOOLEAN NOT NULL DEFAULT FALSE,
    temp_min      FLOAT8,
    temp_max      FLOAT8
);

CREATE TABLE bin_locations (
    id              BIGSERIAL PRIMARY KEY,
    warehouse_id    BIGINT NOT NULL REFERENCES warehouses (id) ON DELETE CASCADE,
    zone            VARCHAR NOT NULL,
    aisle           VARCHAR NOT NULL,
    rack            VARCHAR NOT NULL,
    bin_code        VARCHAR NOT NULL,
    storage_rule_id BIGINT REFERENCES storage_rules (id)
);

CREATE TABLE inventory_items (
    id           BIGSERIAL PRIMARY KEY,
    product_id   BIGINT NOT NULL,
    warehouse_id BIGINT NOT NULL REFERENCES warehouses (id) ON DELETE CASCADE,
    bin_id       BIGINT NOT NULL REFERENCES bin_locations (id) ON DELETE CASCADE,
    quantity     INT NOT NULL DEFAULT 0
);

CREATE TABLE inventory_movements (
    id                BIGSERIAL PRIMARY KEY,
    product_id        BIGINT NOT NULL,
    from_warehouse_id BIGINT REFERENCES warehouses (id),
    to_warehouse_id   BIGINT REFERENCES warehouses (id),
    from_bin_id       BIGINT REFERENCES bin_locations (id),
    to_bin_id         BIGINT REFERENCES bin_locations (id),
    quantity          INT NOT NULL
);
