-- ==========================================================
-- LIST ASSETS OF A WATCHLIST
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_item_list_assets(
    p_watchlist_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE sql
STABLE
AS $$
    SELECT a.*
    FROM watchlist_items wi
    JOIN assets a ON a.asset_id = wi.asset_id
    WHERE wi.watchlist_id = p_watchlist_id
    ORDER BY wi.added_at DESC, a.asset_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;

-- ==========================================================
-- CHECK IF AN ASSET IS IN A WATCHLIST
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_watchlist_item_exists(
    p_watchlist_id UUID,
    p_asset_id UUID
)
RETURNS BOOLEAN
LANGUAGE sql
STABLE
AS $$
    SELECT EXISTS (
        SELECT 1
        FROM watchlist_items
        WHERE watchlist_id = p_watchlist_id
          AND asset_id = p_asset_id
    );
$$;
