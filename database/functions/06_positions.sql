-- ==========================================================
-- GET POSITION BY ACCOUNT AND ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_get_by_account_asset(
    p_account_id UUID,
    p_asset_id UUID
)
RETURNS SETOF positions
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM positions
    WHERE account_id = p_account_id
      AND asset_id = p_asset_id;
$$;

-- ==========================================================
-- LIST POSITIONS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF positions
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
    SELECT p.*
    FROM positions p
    JOIN assets a ON a.asset_id = p.asset_id
    WHERE p.account_id = p_account_id
    ORDER BY a.ticker ASC, p.position_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST POSITIONS BY ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_list_by_asset(
    p_asset_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF positions
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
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
    SELECT p.*
    FROM positions p
    WHERE p.asset_id = p_asset_id
    ORDER BY p.amount DESC, p.position_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- SEARCH POSITIONS BY ASSET NAME OR TICKER (pg_trgm)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_search_by_account(
    p_account_id UUID,
    p_search VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF positions
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_search IS NULL OR LENGTH(TRIM(p_search)) = 0 THEN
        RAISE EXCEPTION 'Search term cannot be empty';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT p.*
    FROM positions p
    JOIN assets a ON a.asset_id = p.asset_id
    WHERE p.account_id = p_account_id
      AND (a.company_name % TRIM(p_search)
           OR a.ticker % UPPER(TRIM(p_search)))
    ORDER BY GREATEST(similarity(a.company_name, TRIM(p_search)),
                      similarity(a.ticker, UPPER(TRIM(p_search)))) DESC,
             p.position_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- PAGINATION - COUNT FUNCTIONS
-- ==========================================================

-- COUNT BY ACCOUNT
CREATE OR REPLACE FUNCTION fn_position_count_by_account(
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
    FROM positions
    WHERE account_id = p_account_id;

    RETURN v_total;
END;
$$;

-- COUNT BY ASSET
CREATE OR REPLACE FUNCTION fn_position_count_by_asset(
    p_asset_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM positions
    WHERE asset_id = p_asset_id;

    RETURN v_total;
END;
$$;

-- COUNT SEARCH BY ACCOUNT
CREATE OR REPLACE FUNCTION fn_position_count_search_by_account(
    p_account_id UUID,
    p_search VARCHAR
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

    IF p_search IS NULL OR LENGTH(TRIM(p_search)) = 0 THEN
        RAISE EXCEPTION 'Search term cannot be empty';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM positions p
    JOIN assets a ON a.asset_id = p.asset_id
    WHERE p.account_id = p_account_id
      AND (a.company_name % TRIM(p_search)
           OR a.ticker % UPPER(TRIM(p_search)));

    RETURN v_total;
END;
$$;
