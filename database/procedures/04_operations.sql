-- ====================================================================
-- CREATE OPERATION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_operation_create(
    IN p_account_id UUID,
    IN p_asset_id UUID,
    IN p_type CHAR(1),
    IN p_amount INT,
    IN p_price DECIMAL(18,6),
    IN p_operation_date DATE,
    INOUT p_operation_id UUID DEFAULT NULL
)
LANGUAGE sql
AS $$
    INSERT INTO operations (account_id, asset_id, type, amount, price, operation_date)
    VALUES (p_account_id, p_asset_id, p_type, p_amount, p_price, p_operation_date)
    RETURNING operation_id;
$$;
