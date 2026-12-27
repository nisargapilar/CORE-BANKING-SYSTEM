CREATE TABLE transfers (
    from_account VARCHAR(12) NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    to_account VARCHAR(12) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    PRIMARY KEY (from_account, idempotency_key)
);

CREATE TABLE audit_logs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    action VARCHAR(30) NOT NULL,
    details VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);