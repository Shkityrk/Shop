-- DDL двух таблиц shipping — сверено с Python-моделью
-- shipping/src/infrastructure/db/models/shipment.py.
--
-- shipment_items.shipment_id — FK ON DELETE CASCADE (Python ondelete="CASCADE").
-- Индексы как в Python-модели (index=True / unique=True):
-- shipments: order_id, user_id, tracking_code (UNIQUE), courier_id.
-- shipment_items: по Python-модели отдельных индексов, кроме PK, нет.
--
-- Типы id — BIGSERIAL (конвенция проекта, как в auth/product/warehouse V1__init.sql),
-- внешние ключи (order_id, user_id, courier_id, product_id) — BIGINT.

CREATE TABLE shipments (
    id            BIGSERIAL PRIMARY KEY,
    order_id      BIGINT NOT NULL,
    user_id       BIGINT NOT NULL,
    address       TEXT NOT NULL,
    tracking_code VARCHAR NOT NULL,
    status        VARCHAR NOT NULL DEFAULT 'created',
    courier_id    BIGINT,
    created_at    TIMESTAMP NOT NULL,
    updated_at    TIMESTAMP NOT NULL
);

CREATE TABLE shipment_items (
    id          BIGSERIAL PRIMARY KEY,
    shipment_id BIGINT NOT NULL REFERENCES shipments (id) ON DELETE CASCADE,
    product_id  BIGINT NOT NULL,
    quantity    INT NOT NULL
);

CREATE INDEX ix_shipments_order_id ON shipments (order_id);
CREATE INDEX ix_shipments_user_id ON shipments (user_id);
CREATE UNIQUE INDEX ix_shipments_tracking_code ON shipments (tracking_code);
CREATE INDEX ix_shipments_courier_id ON shipments (courier_id);
