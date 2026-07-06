CREATE TABLE payments (
    id UUID PRIMARY KEY,
    provider VARCHAR(50) NOT NULL,
    status VARCHAR(30) NOT NULL,
    amount NUMERIC(15,2) NOT NULL,
    description VARCHAR(255),
    external_id VARCHAR(100) UNIQUE,
    qr_code_image TEXT,
    qr_code_text TEXT,
    provider_metadata JSONB,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
