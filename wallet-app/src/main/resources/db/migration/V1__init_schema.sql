CREATE TABLE wallets (
    id              UUID PRIMARY KEY,
    client_id       UUID NOT NULL,
    balance_minor   BIGINT NOT NULL CHECK (balance_minor >= 0),
    currency        VARCHAR(3) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    version         BIGINT NOT NULL DEFAULT 0,
    UNIQUE (client_id, currency)
);

CREATE INDEX idx_wallets_client ON wallets(client_id);

CREATE TABLE transfers (
    id                    UUID PRIMARY KEY,
    source_wallet_id      UUID NOT NULL REFERENCES wallets(id),
    destination_wallet_id UUID NOT NULL REFERENCES wallets(id),
    amount_minor          BIGINT NOT NULL CHECK (amount_minor > 0),
    currency              VARCHAR(3) NOT NULL,
    status                VARCHAR(20) NOT NULL,
    idempotency_key       VARCHAR(64) NOT NULL UNIQUE,
    failure_reason        TEXT,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    completed_at          TIMESTAMPTZ
);

CREATE INDEX idx_transfers_idempotency ON transfers(idempotency_key);
CREATE INDEX idx_transfers_source ON transfers(source_wallet_id);
CREATE INDEX idx_transfers_dest ON transfers(destination_wallet_id);

CREATE TABLE ledger_entries (
    id              UUID PRIMARY KEY,
    transfer_id     UUID NOT NULL REFERENCES transfers(id),
    wallet_id       UUID NOT NULL REFERENCES wallets(id),
    entry_type      VARCHAR(10) NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
    amount_minor    BIGINT NOT NULL,
    currency        VARCHAR(3) NOT NULL,
    balance_after   BIGINT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_ledger_wallet ON ledger_entries(wallet_id, created_at);
CREATE INDEX idx_ledger_transfer ON ledger_entries(transfer_id);

CREATE TABLE outbox_events (
    id              UUID PRIMARY KEY,
    aggregate_type  VARCHAR(50) NOT NULL,
    aggregate_id    UUID NOT NULL,
    event_type      VARCHAR(50) NOT NULL,
    payload         JSONB NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    published_at    TIMESTAMPTZ,
    status          VARCHAR(20) NOT NULL DEFAULT 'PENDING'
);

CREATE INDEX idx_outbox_pending ON outbox_events(status, created_at) 
    WHERE status = 'PENDING';
