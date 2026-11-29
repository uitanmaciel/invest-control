-- ==========================================================
-- WATCHLISTS - CREATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_create(
    IN p_account_id UUID,
    IN p_watchlist_name VARCHAR(20),
    INOUT p_watchlist_id UUID DEFAULT NULL
)
LANGUAGE sql
AS $$
    INSERT INTO watchlists (account_id, watchlist_name)
    VALUES (p_account_id, p_watchlist_name)
    RETURNING watchlist_id;
$$;


-- ==========================================================
-- WATCHLISTS - UPDATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_update(
    IN p_watchlist_id UUID,
    IN p_watchlist_name VARCHAR(20)
)
LANGUAGE sql
AS $$
    UPDATE watchlists
    SET
        watchlist_name = p_watchlist_name,
        updated_at = CURRENT_TIMESTAMP
    WHERE watchlist_id = p_watchlist_id;
$$;


-- ==========================================================
-- WATCHLISTS - DELETE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_delete(
    IN p_watchlist_id UUID
)
LANGUAGE sql
AS $$
    DELETE FROM watchlists
    WHERE watchlist_id = p_watchlist_id;
$$;
