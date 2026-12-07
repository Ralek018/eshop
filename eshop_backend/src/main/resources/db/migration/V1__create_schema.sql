CREATE SEQUENCE shop_user_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE user_address_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE category_seq START WITH 1000 INCREMENT BY 50;
CREATE SEQUENCE product_seq START WITH 1 INCREMENT BY 50;
--CREATE SEQUENCE shopping_cart_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE cart_product_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE user_order_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE order_line_seq START WITH 1 INCREMENT BY 50;
CREATE SEQUENCE payment_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE shop_users (
    user_id BIGINT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,

    CONSTRAINT ck_shop_users_role CHECK (role IN ('ROLE_USER', 'ROLE_ADMIN'))
);

CREATE UNIQUE INDEX ux_shop_users_email_lower
    ON shop_users (lower(email));

CREATE TABLE user_addresses (
    address_id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES shop_users (user_id),
    label VARCHAR(50) NOT NULL,
    first_name VARCHAR(70)  NOT NULL,
    last_name VARCHAR(70) NOT NULL,
    phone_number VARCHAR(30) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    country VARCHAR(100) NOT NULL DEFAULT 'Serbia',
    default_address BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_user_addresses_user
    ON user_addresses (user_id);


CREATE UNIQUE INDEX ux_user_addresses_one_default
    ON user_addresses (user_id) WHERE default_address;


CREATE TABLE categories (
    category_id BIGINT PRIMARY KEY,
    parent_id BIGINT REFERENCES categories (category_id),
    name VARCHAR(100) NOT NULL,
    spec_type VARCHAR(50) NOT NULL DEFAULT 'NONE',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    visible BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ

);

CREATE UNIQUE INDEX ux_categories_parent_lower_name
    ON categories (parent_id, lower(name)) NULLS NOT DISTINCT;

CREATE TABLE products (
    product_id BIGINT PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES categories (category_id),
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(150) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    description TEXT,
    price NUMERIC(12,2) NOT NULL,
    stock_quantity INTEGER NOT NULL,
    image_url VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    specifications jsonb NOT NULL DEFAULT '{}',

    CONSTRAINT ck_products_price CHECK (price > 0),
    CONSTRAINT ck_products_stock CHECK (stock_quantity >= 0)
);

CREATE INDEX idx_products_category
    ON products (category_id);

CREATE UNIQUE INDEX ux_products_category_manufacturer_name
    ON products (category_id, lower(manufacturer), lower(name));

CREATE TABLE shopping_carts (

    user_id BIGINT PRIMARY KEY,

    CONSTRAINT fk_shopping_carts_user
        FOREIGN KEY (user_id) REFERENCES shop_users (user_id)
);

CREATE TABLE cart_products (
    cart_product_id BIGINT PRIMARY KEY,
    cart_id BIGINT NOT NULL REFERENCES shopping_carts (user_id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products (product_id),
    quantity INTEGER NOT NULL,

    CONSTRAINT uq_cart_products_cart_product UNIQUE (cart_id, product_id),
    CONSTRAINT ck_cart_products_quantity CHECK (quantity > 0)
);


CREATE INDEX idx_cart_products_product
    ON cart_products (product_id);

CREATE TABLE user_orders (
    order_id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES shop_users (user_id),
    version BIGINT NOT NULL DEFAULT 0,
    status VARCHAR(30) NOT NULL,
    total_amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    created_at TIMESTAMPTZ NOT NULL,
    reservation_expires_at TIMESTAMPTZ NOT NULL,
    shipping_recipient_name VARCHAR(150) NOT NULL,
    shipping_phone_number VARCHAR(30) NOT NULL,
    shipping_address VARCHAR(255) NOT NULL,
    shipping_city VARCHAR(100) NOT NULL,
    shipping_postal_code VARCHAR(20) NOT NULL,
    shipping_country VARCHAR(100) NOT NULL,

    CONSTRAINT ck_user_orders_status CHECK (status IN (
        'PENDING_PAYMENT', 'PAID', 'PROCESSING', 'SHIPPED',
        'DELIVERED', 'CANCELLED', 'PAYMENT_EXPIRED')),
    CONSTRAINT ck_user_orders_total CHECK (total_amount > 0)
);

CREATE INDEX idx_user_orders_user
    ON user_orders (user_id);


CREATE INDEX idx_user_orders_pending_expiry
    ON user_orders (reservation_expires_at) WHERE status = 'PENDING_PAYMENT';


CREATE TABLE order_lines (
    order_line_id  BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES user_orders (order_id),
    product_id BIGINT NOT NULL REFERENCES products (product_id),
    product_name VARCHAR(150) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    product_price NUMERIC(12,2) NOT NULL,
    quantity INTEGER NOT NULL,

    CONSTRAINT uq_order_lines_order_product UNIQUE (order_id, product_id),
    CONSTRAINT ck_order_lines_quantity CHECK (quantity > 0),
    CONSTRAINT ck_order_lines_price CHECK (product_price > 0)
);

CREATE INDEX idx_order_lines_product
    ON order_lines (product_id);

CREATE TABLE payments (
    payment_id BIGINT PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES user_orders (order_id),
    provider VARCHAR(20) NOT NULL,
    provider_order_id VARCHAR(64),
    provider_capture_id VARCHAR(64),
    status VARCHAR(30) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'EUR',
    failure_reason VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL,
    completed_at TIMESTAMPTZ,

    CONSTRAINT uq_payments_provider_order UNIQUE (provider_order_id),
    CONSTRAINT uq_payments_provider_capture UNIQUE (provider_capture_id),
    CONSTRAINT ck_payments_provider CHECK (provider IN ('PAYPAL')),
    CONSTRAINT ck_payments_status CHECK (status IN (
        'CREATED', 'APPROVAL_PENDING', 'COMPLETED',
        'FAILED', 'CANCELLED', 'REFUNDED')),
    CONSTRAINT ck_payments_amount   CHECK (amount > 0)
);

CREATE INDEX idx_payments_order
    ON payments (order_id);

CREATE UNIQUE INDEX ux_payments_one_completed_per_order
    ON payments (order_id) WHERE status = 'COMPLETED';