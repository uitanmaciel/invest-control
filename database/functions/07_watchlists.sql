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
-- LIST WATCHLISTS BY ACCOUNT, WITH ASSET COUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF vw_watchlist_summary
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_watchlist_summary
    WHERE account_id = p_account_id
    ORDER BY watchlist_name ASC, watchlist_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
