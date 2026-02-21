CREATE TABLE IF NOT EXISTS transfer_instruction (
    id BIGSERIAL PRIMARY KEY,
    transfer_reference VARCHAR(100) UNIQUE NOT NULL,
    source_currency VARCHAR(10) NOT NULL,
    destination_currency VARCHAR(10) NOT NULL,
    amount NUMERIC(19,4) NOT NULL,
    selected_route VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS ledger_entry (
    id BIGSERIAL PRIMARY KEY,
    transfer_reference VARCHAR(100) NOT NULL,
    entry_type VARCHAR(20) NOT NULL,
    amount NUMERIC(19,4) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    posted_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_transfer_reference ON transfer_instruction(transfer_reference);
CREATE INDEX IF NOT EXISTS idx_ledger_reference ON ledger_entry(transfer_reference);
