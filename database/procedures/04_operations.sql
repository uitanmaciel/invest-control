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
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_type IS NULL OR p_type NOT IN ('C', 'V') THEN
        RAISE EXCEPTION 'Invalid operation type';
    END IF;

    IF p_amount IS NULL OR p_amount <= 0 THEN
        RAISE EXCEPTION 'Invalid amount';
    END IF;

    IF p_price IS NULL OR p_price <= 0 THEN
        RAISE EXCEPTION 'Invalid price';
    END IF;

    IF p_operation_date IS NULL THEN
        RAISE EXCEPTION 'Operation date is required';
    END IF;

    INSERT INTO operations (
        account_id,
        asset_id,
        type,
        amount,
        price,
        operation_date
    )
    VALUES (
               p_account_id,
               p_asset_id,
               p_type,
               p_amount,
               p_price,
               p_operation_date
    )
    RETURNING operation_id INTO p_operation_id;
END;
$$;

-- ====================================================================
-- UPDATE OPERATION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_operation_update(
    IN p_operation_id UUID,
    IN p_type CHAR(1),
    IN p_amount INT,
    IN p_price DECIMAL(18,6),
    IN p_operation_date DATE
)
LANGUAGE plpgsql
AS $$
DECLARE
v_account_id UUID;
BEGIN
    SELECT account_id
    INTO v_account_id
    FROM operations
    WHERE operation_id = p_operation_id;

    IF NOT FOUND THEN
            RAISE EXCEPTION 'Operation not found';
    END IF;

    -- Serialize changes to this account.
    PERFORM 1
    FROM accounts
    WHERE account_id = v_account_id
    FOR UPDATE;

    -- Lock and confirm the operation still exists.
    PERFORM 1
    FROM operations
    WHERE operation_id = p_operation_id
    FOR UPDATE;

    IF NOT FOUND THEN
            RAISE EXCEPTION 'Operation not found';
    END IF;

    -- Processed operations cannot be changed directly.
    IF EXISTS (
        SELECT 1
        FROM transactions
        WHERE operation_id = p_operation_id
    ) THEN
        RAISE EXCEPTION
            'Processed operation cannot be updated directly';
    END IF;

    IF p_type IS NULL OR p_type NOT IN ('C', 'V') THEN
        RAISE EXCEPTION 'Invalid operation type';
    END IF;

    IF p_amount IS NULL OR p_amount <= 0 THEN
        RAISE EXCEPTION 'Invalid amount';
    END IF;

    IF p_price IS NULL OR p_price <= 0 THEN
        RAISE EXCEPTION 'Invalid price';
    END IF;

    IF p_operation_date IS NULL THEN
        RAISE EXCEPTION 'Operation date is required';
    END IF;

    UPDATE operations
    SET
        type = p_type,
        amount = p_amount,
        price = p_price,
        operation_date = p_operation_date,
        updated_at = CURRENT_TIMESTAMP
    WHERE operation_id = p_operation_id;
END;
$$;

-- ====================================================================
-- DELETE OPERATION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_operation_delete(
    IN p_operation_id UUID
)
LANGUAGE plpgsql
AS $$
DECLARE
v_account_id UUID;
BEGIN
    SELECT account_id
    INTO v_account_id
    FROM operations
    WHERE operation_id = p_operation_id;

    IF NOT FOUND THEN
            RAISE EXCEPTION 'Operation not found';
    END IF;

    PERFORM 1
    FROM accounts
    WHERE account_id = v_account_id
    FOR UPDATE;

    PERFORM 1
    FROM operations
    WHERE operation_id = p_operation_id
    FOR UPDATE;

    IF NOT FOUND THEN
            RAISE EXCEPTION 'Operation not found';
    END IF;

    -- Preserve the financial history.
    IF EXISTS (
        SELECT 1
        FROM transactions
        WHERE operation_id = p_operation_id
    ) THEN
        RAISE EXCEPTION
            'Processed operation cannot be deleted directly';
    END IF;

    DELETE FROM operations
    WHERE operation_id = p_operation_id;
END;
$$;