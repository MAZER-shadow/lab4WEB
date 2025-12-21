
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS hit (
    id BIGSERIAL PRIMARY KEY,
    x NUMERIC(30, 15),
    y NUMERIC(30, 15),
    r INTEGER NOT NULL,
    hit_status BOOLEAN NOT NULL,
    execution_time BIGINT NOT NULL,
    time_start TIMESTAMPTZ NOT NULL,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_hit_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_hit_user_id ON hit(user_id);
CREATE INDEX IF NOT EXISTS idx_hit_time_start ON hit(time_start DESC);
