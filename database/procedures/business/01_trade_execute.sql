CREATE OR REPLACE PROCEDURE sp_trade_execute(
    IN p_account_id UUID,
    IN p_asset_id UUID,
    IN p_type CHAR(1),
    IN p_amount INT,
    IN p_price DECIMAL(18,6),
    IN p_operation_date DATE,
    INOUT p_operation_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_value DECIMAL(18,2);
    v_transaction_type CHAR(1);
    v_transaction_id UUID;
BEGIN
    -- Prevent concurrent trades on the same account.
    PERFORM 1
    FROM accounts
    WHERE account_id = p_account_id
    FOR UPDATE;

    -- Calculate financial value.
    v_value := ROUND(p_amount * p_price, 2);

    -- Define financial movement.
    IF p_type = 'C' THEN
        v_transaction_type := 'D';
        v_value := -v_value;
    ELSE
        v_transaction_type := 'C';
    END IF;

    -- 1. Register operation.
    CALL sp_operation_create(
        p_account_id,
        p_asset_id,
        p_type,
        p_amount,
        p_price,
        p_operation_date,
        p_operation_id
    );

    -- 2. Register financial transaction.
    CALL sp_transaction_create(
        p_account_id,
        p_operation_id,
        v_transaction_type,
        v_value,
        NULL,
        v_transaction_id
    );

    -- 3. Recalculate consolidated position.
    CALL sp_position_recalculate(
        p_account_id,
        p_asset_id
    );
END;
$$;
