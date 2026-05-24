CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    email       VARCHAR(160) NOT NULL UNIQUE,
    telefone    VARCHAR(20),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE client_profiles (
    user_id     BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE driver_profiles (
    user_id     BIGINT PRIMARY KEY REFERENCES users(id) ON DELETE CASCADE,
    cnh         VARCHAR(20) NOT NULL UNIQUE,
    ativo       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE rides (
    id              BIGSERIAL PRIMARY KEY,
    client_user_id  BIGINT NOT NULL REFERENCES users(id),
    driver_user_id  BIGINT REFERENCES users(id),
    origem          VARCHAR(255) NOT NULL,
    destino         VARCHAR(255) NOT NULL,
    status          VARCHAR(20) NOT NULL,
    version         BIGINT NOT NULL DEFAULT 0,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    accepted_at     TIMESTAMP,
    completed_at    TIMESTAMP,
    CONSTRAINT chk_origem_not_blank CHECK (LENGTH(TRIM(origem)) > 0),
    CONSTRAINT chk_destino_not_blank CHECK (LENGTH(TRIM(destino)) > 0),
    CONSTRAINT chk_status_valid CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_rides_status ON rides(status);
CREATE INDEX idx_rides_driver ON rides(driver_user_id);
CREATE INDEX idx_rides_client ON rides(client_user_id);
CREATE INDEX idx_rides_created_at ON rides(created_at);
