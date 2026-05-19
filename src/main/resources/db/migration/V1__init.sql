-- ============================================================
-- Reportage Market - initial schema (V1)
-- ============================================================

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    display_name    VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL,
    enabled         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP    NOT NULL
);

CREATE TABLE vendors (
    id              UUID PRIMARY KEY,
    user_id         UUID         NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    store_name      VARCHAR(120) NOT NULL,
    store_slug      VARCHAR(120) NOT NULL UNIQUE,
    bio             TEXT,
    verified        BOOLEAN      NOT NULL DEFAULT FALSE,
    payout_account  VARCHAR(120),
    created_at      TIMESTAMP    NOT NULL
);

CREATE TABLE categories (
    id   UUID PRIMARY KEY,
    name VARCHAR(80)  NOT NULL UNIQUE,
    slug VARCHAR(80)  NOT NULL UNIQUE
);

CREATE TABLE reportages (
    id            UUID PRIMARY KEY,
    vendor_id     UUID           NOT NULL REFERENCES vendors (id) ON DELETE CASCADE,
    title         VARCHAR(200)   NOT NULL,
    slug          VARCHAR(220)   NOT NULL UNIQUE,
    summary       TEXT           NOT NULL,
    body          TEXT,
    content_url   VARCHAR(500),
    price         NUMERIC(12, 2) NOT NULL,
    currency      VARCHAR(3)     NOT NULL,
    status        VARCHAR(20)    NOT NULL,
    published_at  TIMESTAMP,
    created_at    TIMESTAMP      NOT NULL,
    updated_at    TIMESTAMP      NOT NULL
);

CREATE INDEX idx_reportages_status        ON reportages (status);
CREATE INDEX idx_reportages_vendor_status ON reportages (vendor_id, status);

CREATE TABLE reportage_categories (
    reportage_id UUID NOT NULL REFERENCES reportages (id) ON DELETE CASCADE,
    category_id  UUID NOT NULL REFERENCES categories (id) ON DELETE CASCADE,
    PRIMARY KEY (reportage_id, category_id)
);

CREATE TABLE orders (
    id            UUID PRIMARY KEY,
    buyer_id      UUID           NOT NULL REFERENCES users (id),
    status        VARCHAR(20)    NOT NULL,
    total_amount  NUMERIC(12, 2) NOT NULL,
    currency      VARCHAR(3)     NOT NULL,
    created_at    TIMESTAMP      NOT NULL,
    paid_at       TIMESTAMP
);

CREATE INDEX idx_orders_buyer ON orders (buyer_id);

CREATE TABLE order_items (
    id            UUID PRIMARY KEY,
    order_id      UUID           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    reportage_id  UUID           NOT NULL REFERENCES reportages (id),
    unit_price    NUMERIC(12, 2) NOT NULL,
    currency      VARCHAR(3)     NOT NULL
);

CREATE INDEX idx_order_items_order ON order_items (order_id);

CREATE TABLE purchases (
    id            UUID PRIMARY KEY,
    buyer_id      UUID      NOT NULL REFERENCES users (id),
    reportage_id  UUID      NOT NULL REFERENCES reportages (id),
    order_id      UUID      NOT NULL REFERENCES orders (id),
    granted_at    TIMESTAMP NOT NULL,
    CONSTRAINT uq_purchases_buyer_reportage UNIQUE (buyer_id, reportage_id)
);

CREATE INDEX idx_purchases_buyer ON purchases (buyer_id);
