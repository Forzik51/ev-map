CREATE TABLE auth_rate_limit (
    scope varchar(32) NOT NULL,
    key_hash char(64) NOT NULL,
    window_start bigint NOT NULL,
    attempts integer NOT NULL CHECK (attempts > 0),
    expires_at timestamptz NOT NULL,
    PRIMARY KEY (scope, key_hash, window_start)
);
CREATE INDEX auth_rate_limit_expiry_idx ON auth_rate_limit(expires_at);
