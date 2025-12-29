-- Tabela USERS
CREATE TABLE users (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_users_email ON users(email);

-- Tabela PRODUCTS
CREATE TABLE products (
    id VARCHAR(36) NOT NULL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    sku VARCHAR(50) NOT NULL UNIQUE,
    preco DECIMAL(19,2) NOT NULL CHECK (preco >= 0),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_products_sku ON products(sku);

