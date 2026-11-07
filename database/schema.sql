CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- ====================================================================
-- CLIENTS
-- ====================================================================
CREATE TABLE clients
(
    client_id       UUID PRIMARY KEY DEFAULT uuidv7(),
    name            VARCHAR(100) NOT NULL,
    cpf             VARCHAR(255) NOT NULL,
    email           VARCHAR(100) NOT NULL,
    phone           VARCHAR(20),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ,

    CONSTRAINT uq_clients_cpf UNIQUE (cpf),
    CONSTRAINT uq_clients_email UNIQUE (email),

    CONSTRAINT ck_clients_name
        CHECK (LENGTH(TRIM(name)) > 0),

    CONSTRAINT ck_clients_cpf
        CHECK (LENGTH(TRIM(cpf)) > 0),

    CONSTRAINT ck_clients_email
        CHECK (LENGTH(TRIM(email)) > 0)
);

CREATE INDEX idx_clients_name ON clients(name);
CREATE INDEX idx_clients_name_trgm ON clients USING GIN (name gin_trgm_ops);

-- ====================================================================
-- ACCOUNTS
-- ====================================================================
CREATE TABLE accounts
(
    account_id      UUID PRIMARY KEY DEFAULT uuidv7(),
    client_id       UUID NOT NULL,
    number          VARCHAR(30) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    opened_at       TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMPTZ,

    CONSTRAINT uq_accounts_number UNIQUE (number),

    CONSTRAINT fk_accounts_client
        FOREIGN KEY (client_id)
        REFERENCES clients(client_id)
        ON DELETE RESTRICT,

    CONSTRAINT ck_accounts_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'CLOSED')),

    CONSTRAINT ck_accounts_number
        CHECK (LENGTH(TRIM(number)) > 0)
);

-- account numbers are 6 digits, zero-padded, handed out in order (see sp_client_create)
CREATE SEQUENCE IF NOT EXISTS seq_account_number START WITH 1;

CREATE INDEX idx_accounts_client_status ON accounts(client_id, status);

-- ====================================================================
-- ASSETS
-- ====================================================================
CREATE TABLE assets
(
    asset_id            UUID PRIMARY KEY DEFAULT uuidv7(),
    ticker              VARCHAR(20) NOT NULL,
    company_name        VARCHAR(100) NOT NULL,
    type                VARCHAR(20) NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ,

    CONSTRAINT uq_assets_ticker UNIQUE (ticker),

    CONSTRAINT ck_assets_ticker
        CHECK (LENGTH(TRIM(ticker)) > 0),

    CONSTRAINT ck_assets_company_name
        CHECK (LENGTH(TRIM(company_name)) > 0),

    CONSTRAINT ck_assets_type
        CHECK (LENGTH(TRIM(type)) > 0)
);

CREATE INDEX idx_assets_type ON assets(type);
CREATE INDEX idx_assets_company_name_trgm ON assets USING GIN (company_name gin_trgm_ops);
CREATE INDEX idx_assets_ticker_trgm ON assets USING GIN (ticker gin_trgm_ops);

-- ====================================================================
-- OPERATIONS
-- ====================================================================
CREATE TABLE operations
(
    operation_id        UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id          UUID NOT NULL,
    type                CHAR(1) NOT NULL,
    asset_id            UUID NOT NULL,
    amount              INT NOT NULL,
    price               DECIMAL(18,6) NOT NULL,
    operation_date      DATE NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ,

    CONSTRAINT fk_operations_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_operations_asset
        FOREIGN KEY (asset_id)
        REFERENCES assets(asset_id)
        ON DELETE RESTRICT,

    CONSTRAINT uq_operations_id_account UNIQUE (operation_id, account_id),

    CONSTRAINT ck_operations_type
        CHECK (type IN ('C', 'V')),

    CONSTRAINT ck_operations_amount
        CHECK (amount > 0),

    CONSTRAINT ck_operations_price
        CHECK ( price > 0)
);

CREATE INDEX idx_operations_account_date ON operations(account_id, operation_date);
CREATE INDEX idx_operations_asset_id ON operations(asset_id);
CREATE INDEX idx_operations_operation_date ON operations(operation_date);

-- ====================================================================
-- POSITIONS
-- ====================================================================
CREATE TABLE positions
(
    position_id         UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id          UUID NOT NULL,
    asset_id            UUID NOT NULL,
    amount              INT NOT NULL,
    average_price       DECIMAL(18,6) NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ,

    CONSTRAINT uq_positions_account_asset UNIQUE (account_id, asset_id),

    CONSTRAINT fk_positions_account
        FOREIGN KEY (account_id)
            REFERENCES accounts(account_id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_positions_asset
        FOREIGN KEY (asset_id)
            REFERENCES assets(asset_id)
            ON DELETE RESTRICT,

    CONSTRAINT ck_positions_average_price
        CHECK ( average_price >= 0)
);

CREATE INDEX idx_positions_asset_id ON positions(asset_id);

-- ====================================================================
-- TRANSACTIONS
-- ====================================================================
CREATE TABLE transactions
(
    transaction_id      UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id          UUID NOT NULL,
    operation_id        UUID,
    type                CHAR(1) NOT NULL,
    value               DECIMAL(18, 2) NOT NULL,
    transaction_date    TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_id)
            REFERENCES accounts(account_id)
            ON DELETE RESTRICT,

    CONSTRAINT fk_transactions_operation_account
        FOREIGN KEY (operation_id, account_id)
        REFERENCES operations(operation_id, account_id)
        ON DELETE RESTRICT,

    CONSTRAINT up_transaction_operation UNIQUE (operation_id),

    CONSTRAINT ck_transactions_type
        CHECK (type IN ('C', 'D'))
);

CREATE INDEX idx_transactions_account_date ON transactions(account_id, transaction_date);
CREATE INDEX idx_transactions_type ON transactions(type);

-- ====================================================================
-- REALIZED_RESULTS
-- ====================================================================
CREATE TABLE realized_results
(
    result_id           UUID PRIMARY KEY DEFAULT uuidv7(),
    operation_id        UUID NOT NULL,
    account_id          UUID NOT NULL,
    cost_value          DECIMAL(18,2) NOT NULL,
    profit_loss         DECIMAL(18,2) NOT NULL,
    return_rate         DECIMAL(10,4) NOT NULL,
    result_date         DATE NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uq_realized_results_operation UNIQUE (operation_id),

    CONSTRAINT fk_realized_results_operation_account
        FOREIGN KEY (operation_id, account_id)
        REFERENCES operations(operation_id, account_id)
        ON DELETE CASCADE,

    CONSTRAINT ck_realized_results_cost_value
        CHECK (cost_value > 0)
);

CREATE INDEX idx_realized_results_account_date ON realized_results(account_id, result_date);

-- ====================================================================
-- WATCHLISTS
-- ====================================================================
CREATE TABLE watchlists
(
    watchlist_id        UUID PRIMARY KEY DEFAULT uuidv7(),
    account_id          UUID NOT NULL,
    watchlist_name      VARCHAR(20) NOT NULL,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          TIMESTAMPTZ,

    CONSTRAINT fk_watchlists_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(account_id)
        ON DELETE RESTRICT,

    CONSTRAINT ck_watchlists_name
        CHECK (LENGTH(TRIM(watchlist_name)) > 0),

    CONSTRAINT uq_watchlists_account_name UNIQUE (account_id, watchlist_name)
);

CREATE INDEX idx_watchlists_account ON watchlists(account_id);
CREATE INDEX idx_watchlists_name_trgm ON watchlists USING GIN (watchlist_name gin_trgm_ops);

-- ====================================================================
-- WATCHLIST_ITEMS
-- ====================================================================
CREATE TABLE watchlist_items
(
    watchlist_id        UUID NOT NULL,
    asset_id            UUID NOT NULL,
    added_at            TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_watchlist_items
        PRIMARY KEY (watchlist_id, asset_id),

    CONSTRAINT fk_watchlist_items_watchlist
        FOREIGN KEY (watchlist_id)
            REFERENCES watchlists(watchlist_id)
            ON DELETE CASCADE,

    CONSTRAINT fk_watchlist_items_asset
        FOREIGN KEY (asset_id)
            REFERENCES assets(asset_id)
            ON DELETE RESTRICT
);

CREATE INDEX idx_watchlists_items_asset ON watchlist_items(asset_id);