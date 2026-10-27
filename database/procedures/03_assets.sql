-- ====================================================================
-- CREATE ASSET
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_asset_create(
    IN p_ticker VARCHAR(20),
    IN p_company_name VARCHAR(100),
    IN p_type VARCHAR(20),
    INOUT p_asset_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO assets (ticker, company_name, type)
    VALUES (UPPER(TRIM(p_ticker)), TRIM(p_company_name), UPPER(TRIM(p_type)))
        RETURNING asset_id INTO p_asset_id;
END;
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
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE assets
    SET
        ticker = UPPER(TRIM(p_ticker)),
        company_name = TRIM(p_company_name),
        type = UPPER(TRIM(p_type)),
        updated_at = CURRENT_TIMESTAMP
    WHERE asset_id = p_asset_id;

    IF NOT FOUND THEN
            RAISE EXCEPTION
                'Asset not found: %', p_asset_id;
    END IF;
END;
$$;

-- ====================================================================
-- DELETE ASSET
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_asset_delete(
    IN p_asset_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
    DELETE FROM assets
    WHERE asset_id = p_asset_id;

    IF NOT FOUND THEN
            RAISE EXCEPTION
                'Asset not found: %', p_asset_id;
    END IF;
END;
$$;
