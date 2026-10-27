-- ==========================================================
-- LIST REALIZED RESULTS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF realized_results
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
    SELECT r.*
    FROM realized_results r
    WHERE r.account_id = p_account_id
    ORDER BY r.result_date DESC, r.result_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST REALIZED RESULTS BY ACCOUNT AND ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_list_by_account_asset(
    p_account_id UUID,
    p_asset_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF realized_results
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT r.*
    FROM realized_results r
    JOIN operations o ON o.operation_id = r.operation_id
    WHERE r.account_id = p_account_id
      AND o.asset_id = p_asset_id
    ORDER BY r.result_date DESC, r.result_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- TOTAL PROFIT/LOSS BY ACCOUNT, OPTIONAL PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_total_by_account(
    p_account_id UUID,
    p_start_date DATE DEFAULT NULL,
    p_end_date DATE DEFAULT NULL
)
RETURNS DECIMAL(18,2)
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total DECIMAL(18,2);
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF (p_start_date IS NULL) <> (p_end_date IS NULL)
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    SELECT COALESCE(SUM(profit_loss), 0)
    INTO v_total
    FROM realized_results
    WHERE account_id = p_account_id
      AND (p_start_date IS NULL
           OR result_date BETWEEN p_start_date AND p_end_date);

    RETURN v_total;
END;
$$;

-- ==========================================================
-- COUNT BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_count_by_account(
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
    FROM realized_results
    WHERE account_id = p_account_id;

    RETURN v_total;
END;
$$;
