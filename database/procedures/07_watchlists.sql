
-- ==========================================================
-- WATCHLISTS - CREATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_create(
    IN p_account_id UUID,
    IN p_watchlist_name VARCHAR(20),
    INOUT p_watchlist_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
END IF;

    IF p_watchlist_name IS NULL
       OR LENGTH(TRIM(p_watchlist_name)) = 0 THEN
        RAISE EXCEPTION 'Watchlist name cannot be empty';
END IF;

INSERT INTO watchlists (
    account_id,
    watchlist_name
)
VALUES (
           p_account_id,
           TRIM(p_watchlist_name)
       )
    RETURNING watchlist_id INTO p_watchlist_id;
END;
$$;


-- ==========================================================
-- WATCHLISTS - UPDATE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_update(
    IN p_watchlist_id UUID,
    IN p_watchlist_name VARCHAR(20)
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
END IF;

    IF p_watchlist_name IS NULL
       OR LENGTH(TRIM(p_watchlist_name)) = 0 THEN
        RAISE EXCEPTION 'Watchlist name cannot be empty';
END IF;

UPDATE watchlists
SET
    watchlist_name = TRIM(p_watchlist_name),
    updated_at = CURRENT_TIMESTAMP
WHERE watchlist_id = p_watchlist_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Watchlist not found: %', p_watchlist_id;
END IF;
END;
$$;


-- ==========================================================
-- WATCHLISTS - DELETE
-- ==========================================================
CREATE OR REPLACE PROCEDURE sp_watchlist_delete(
    IN p_watchlist_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_watchlist_id IS NULL THEN
        RAISE EXCEPTION 'Watchlist ID cannot be null';
END IF;

DELETE FROM watchlists
WHERE watchlist_id = p_watchlist_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Watchlist not found: %', p_watchlist_id;
END IF;
END;
$$;
