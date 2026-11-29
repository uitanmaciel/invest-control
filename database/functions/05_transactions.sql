-- ==========================================================
-- GET TRANSACTION BY ID
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_get_by_id(
    p_transaction_id UUID
)
RETURNS SETOF transactions
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM transactions
    WHERE transaction_id = p_transaction_id;
$$;

-- ==========================================================
-- LIST TRANSACTIONS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF transactions
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM transactions
    WHERE account_id = p_account_id
    ORDER BY transaction_date DESC, transaction_id DESC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;

-- ==========================================================
-- GET ACCOUNT BALANCE (sum of credits and debits)
-- Debits are stored negative, so the balance is the plain sum.
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_balance_by_account(
    p_account_id UUID
)
RETURNS DECIMAL(18,2)
LANGUAGE sql
STABLE
AS $$
    -- an unknown account has no row in the view: its balance is zero
    SELECT COALESCE(
        (SELECT balance FROM vw_account_balance WHERE account_id = p_account_id),
        0.00)::DECIMAL(18,2);
$$;

-- ==========================================================
-- LIST ACCOUNTS WITH NEGATIVE BALANCE (largest debt first)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_list_negative_balances(
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS TABLE (
    account_number VARCHAR,
    client_name VARCHAR,
    balance DECIMAL(18,2)
)
LANGUAGE sql
STABLE
AS $$
    SELECT a.number, c.name, SUM(t.value)::DECIMAL(18,2)
    FROM accounts a
    JOIN clients c ON c.client_id = a.client_id
    JOIN transactions t ON t.account_id = a.account_id
    GROUP BY a.account_id, a.number, c.name
    HAVING SUM(t.value) < 0
    ORDER BY SUM(t.value) ASC, a.number ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
