CREATE TABLE clients (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    api_key VARCHAR(255) NOT NULL UNIQUE,
    rate_limit INT NOT NULL,
    rate_limit_window_seconds INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE request_logs (
    id BIGSERIAL PRIMARY KEY,
    client_id BIGINT NOT NULL REFERENCES clients(id),
    endpoint VARCHAR(255) NOT NULL,
    requested_at TIMESTAMP NOT NULL DEFAULT now(),
    allowed BOOLEAN NOT NULL
);

CREATE INDEX idx_request_logs_client_id ON request_logs(client_id);
CREATE INDEX idx_request_logs_requested_at ON request_logs(requested_at);
