-- ==========================================================
-- LIST ASSETS OF A WATCHLIST
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_item_list_assets(
    p_watchlist_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT a.*
    FROM watchlist_items wi
    JOIN assets a ON a.asset_id = wi.asset_id
    WHERE wi.watchlist_id = p_watchlist_id
    ORDER BY wi.added_at DESC, a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST WATCHLISTS THAT CONTAIN AN ASSET (within an account)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_item_list_watchlists_by_asset(
    p_account_id UUID,
    p_asset_id UUID
)
RETURNS SETOF watchlists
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

    RETURN QUERY
    SELECT w.*
    FROM watchlists w
    JOIN watchlist_items wi ON wi.watchlist_id = w.watchlist_id
    WHERE w.account_id = p_account_id
      AND wi.asset_id = p_asset_id
    ORDER BY w.watchlist_name ASC, w.watchlist_id ASC;
END;
$$;

-- ==========================================================
-- SEARCH ASSETS INSIDE A WATCHLIST (pg_trgm)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_item_search_assets(
    p_watchlist_id UUID,
    p_search VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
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
    SELECT a.*
    FROM watchlist_items wi
    JOIN assets a ON a.asset_id = wi.asset_id
    WHERE wi.watchlist_id = p_watchlist_id
      AND (a.company_name % TRIM(p_search)
           OR a.ticker % UPPER(TRIM(p_search)))
    ORDER BY GREATEST(similarity(a.company_name, TRIM(p_search)),
                      similarity(a.ticker, UPPER(TRIM(p_search)))) DESC,
             a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- PAGINATION - COUNT FUNCTIONS
-- ==========================================================

-- COUNT ASSETS IN WATCHLIST
CREATE OR REPLACE FUNCTION fn_watchlist_item_count_by_watchlist(
    p_watchlist_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM watchlist_items
    WHERE watchlist_id = p_watchlist_id;

    RETURN v_total;
END;
$$;

-- COUNT SEARCH IN WATCHLIST
CREATE OR REPLACE FUNCTION fn_watchlist_item_count_search_assets(
    p_watchlist_id UUID,
    p_search VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
    END IF;

    IF p_search IS NULL OR LENGTH(TRIM(p_search)) = 0 THEN
        RAISE EXCEPTION 'Search term cannot be empty';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM watchlist_items wi
    JOIN assets a ON a.asset_id = wi.asset_id
    WHERE wi.watchlist_id = p_watchlist_id
      AND (a.company_name % TRIM(p_search)
           OR a.ticker % UPPER(TRIM(p_search)));

    RETURN v_total;
END;
$$;
