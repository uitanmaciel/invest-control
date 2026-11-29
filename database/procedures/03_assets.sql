-- ====================================================================
-- CREATE ASSET
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_asset_create(
    IN p_ticker VARCHAR(20),
    IN p_company_name VARCHAR(100),
    IN p_type VARCHAR(20),
    INOUT p_asset_id UUID DEFAULT NULL
)
LANGUAGE sql
AS $$
    INSERT INTO assets (ticker, company_name, type)
    VALUES (p_ticker, p_company_name, p_type)
    RETURNING asset_id;
$$;

-- ====================================================================
-- UPDATE ASSET
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_asset_update(
    IN p_asset_id UUID,
    IN p_ticker VARCHAR(20),
    IN p_company_name VARCHAR(100),
    IN p_type VARCHAR(20)
)
LANGUAGE sql
AS $$
    UPDATE assets
    SET
        ticker = p_ticker,
        company_name = p_company_name,
        type = p_type,
        updated_at = CURRENT_TIMESTAMP
    WHERE asset_id = p_asset_id;
$$;

-- ====================================================================
-- DELETE ASSET
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_asset_delete(
    IN p_asset_id UUID
)
LANGUAGE sql
AS $$
    DELETE FROM assets
    WHERE asset_id = p_asset_id;
$$;
