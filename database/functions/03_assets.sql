-- ==========================================================
-- GET ASSET BY ID
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_asset_get_by_id(
    p_asset_id UUID
)
RETURNS SETOF assets
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM assets
    WHERE asset_id = p_asset_id;
$$;

-- ==========================================================
-- GET ASSET BY TICKER
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_asset_get_by_ticker(
    p_ticker VARCHAR
)
RETURNS SETOF assets
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM assets
    WHERE ticker = p_ticker;
$$;
