-- ==========================================================
-- CREATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_item_create(
    IN p_watchlist_id UUID,
    IN p_asset_id UUID
)
LANGUAGE sql
AS $$
    INSERT INTO watchlist_items (watchlist_id, asset_id)
    VALUES (p_watchlist_id, p_asset_id);
$$;


-- ==========================================================
-- DELETE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_item_delete(
    IN p_watchlist_id UUID,
    IN p_asset_id UUID
)
LANGUAGE sql
AS $$
    DELETE FROM watchlist_items
    WHERE watchlist_id = p_watchlist_id
      AND asset_id = p_asset_id;
$$;
