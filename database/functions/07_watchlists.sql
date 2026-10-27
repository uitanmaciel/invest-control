-- ==========================================================
-- GET WATCHLIST BY ID
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_get_by_id(
    p_watchlist_id UUID
)
RETURNS SETOF watchlists
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM watchlists
    WHERE watchlist_id = p_watchlist_id;
$$;

-- ==========================================================
-- LIST WATCHLISTS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF watchlists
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
    SELECT w.*
    FROM watchlists w
    WHERE w.account_id = p_account_id
    ORDER BY w.watchlist_name ASC, w.watchlist_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- SEARCH WATCHLISTS BY NAME (pg_trgm)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_search_by_name(
    p_account_id UUID,
    p_name VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF watchlists
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_name IS NULL OR LENGTH(TRIM(p_name)) = 0 THEN
        RAISE EXCEPTION 'Name cannot be empty';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT w.*
    FROM watchlists w
    WHERE w.account_id = p_account_id
      AND w.watchlist_name % TRIM(p_name)
    ORDER BY similarity(w.watchlist_name, TRIM(p_name)) DESC,
             w.watchlist_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- PAGINATION - COUNT FUNCTIONS
-- ==========================================================

-- COUNT BY ACCOUNT
CREATE OR REPLACE FUNCTION fn_watchlist_count_by_account(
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
    FROM watchlists
    WHERE account_id = p_account_id;

    RETURN v_total;
END;
$$;

-- COUNT SEARCH BY NAME
CREATE OR REPLACE FUNCTION fn_watchlist_count_search_by_name(
    p_account_id UUID,
    p_name VARCHAR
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

    IF p_name IS NULL OR LENGTH(TRIM(p_name)) = 0 THEN
        RAISE EXCEPTION 'Name cannot be empty';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM watchlists
    WHERE account_id = p_account_id
      AND watchlist_name % TRIM(p_name);

    RETURN v_total;
END;
$$;
