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
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT t.*
    FROM transactions t
    WHERE t.account_id = p_account_id
    ORDER BY t.transaction_date DESC,
             t.transaction_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST TRANSACTIONS BY ACCOUNT AND PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_list_by_account_period(
    p_account_id UUID,
    p_start_date DATE,
    p_end_date DATE,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF transactions
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    -- Half-open range keeps the whole end day (timestamptz column).
    RETURN QUERY
    SELECT t.*
    FROM transactions t
    WHERE t.account_id = p_account_id
      AND t.transaction_date >= p_start_date
      AND t.transaction_date < (p_end_date + 1)
    ORDER BY t.transaction_date DESC,
             t.transaction_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- GET ACCOUNT BALANCE (sum of credits and debits)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_transaction_balance_by_account(
    p_account_id UUID
)
RETURNS DECIMAL(18,2)
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_balance DECIMAL(18,2);
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    -- Trade debits are stored negative; manual 'D' values follow the caller's sign.
    SELECT COALESCE(SUM(value), 0)
    INTO v_balance
    FROM transactions
    WHERE account_id = p_account_id;

    RETURN v_balance;
END;
$$;

-- ==========================================================
-- PAGINATION - COUNT FUNCTIONS
-- ==========================================================

-- COUNT BY ACCOUNT
CREATE OR REPLACE FUNCTION fn_transaction_count_by_account(
    p_account_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM transactions
    WHERE account_id = p_account_id;

    RETURN v_total;
END;
$$;

-- COUNT BY ACCOUNT AND PERIOD
CREATE OR REPLACE FUNCTION fn_transaction_count_by_account_period(
    p_account_id UUID,
    p_start_date DATE,
    p_end_date DATE
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM transactions
    WHERE account_id = p_account_id
      AND transaction_date >= p_start_date
      AND transaction_date < (p_end_date + 1);

    RETURN v_total;
END;
$$;
