-- ==========================================================
-- CREATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_item_create(
    IN p_watchlist_id UUID,
    IN p_asset_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
END IF;

    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
END IF;

INSERT INTO watchlist_items (
    watchlist_id,
    asset_id
)
VALUES (
           p_watchlist_id,
           p_asset_id
       );
END;
$$;


-- ==========================================================
-- DELETE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_item_delete(
    IN p_watchlist_id UUID,
    IN p_asset_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
END IF;

    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
END IF;

DELETE FROM watchlist_items
WHERE watchlist_id = p_watchlist_id
  AND asset_id = p_asset_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Asset not found in watchlist';
END IF;
END;
$$;
