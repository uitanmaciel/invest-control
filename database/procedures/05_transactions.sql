-- ====================================================================
-- CREATE TRANSACTION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_transaction_create(
    IN p_account_id UUID,
    IN p_operation_id UUID,
    IN p_type CHAR(1),
    IN p_value DECIMAL(18,2),
    IN p_transaction_date TIMESTAMPTZ,
    INOUT p_transaction_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_type IS NULL OR p_type NOT IN ('C', 'D') THEN
        RAISE EXCEPTION 'Invalid transaction type';
    END IF;

    IF p_value IS NULL THEN
        RAISE EXCEPTION 'Transaction value cannot be null';
    END IF;

    -- Ensure the account exists and serialize writes.
    PERFORM 1
    FROM accounts
    WHERE account_id = p_account_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Account not found';
    END IF;

    -- The composite FK validates account consistency
    -- when an operation is provided.
    INSERT INTO transactions (
        account_id,
        operation_id,
        type,
        value,
        transaction_date
    )
    VALUES (
        p_account_id,
        p_operation_id,
        p_type,
        p_value,
        COALESCE(p_transaction_date, CURRENT_TIMESTAMP)
    )
    RETURNING transaction_id INTO p_transaction_id;
END;
$$;

-- ====================================================================
-- UPDATE TRANSACTION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_transaction_update(
    IN p_transaction_id UUID,
    IN p_type CHAR(1),
    IN p_value DECIMAL(18,2),
    IN p_transaction_date TIMESTAMPTZ
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_account_id UUID;
BEGIN
    IF p_transaction_id IS NULL THEN
        RAISE EXCEPTION 'Transaction ID cannot be null';
    END IF;

    IF p_type IS NULL OR p_type NOT IN ('C', 'D') THEN
        RAISE EXCEPTION 'Invalid transaction type';
    END IF;

    IF p_value IS NULL THEN
        RAISE EXCEPTION 'Transaction value cannot be null';
    END IF;

    IF p_transaction_date IS NULL THEN
        RAISE EXCEPTION 'Transaction date cannot be null';
    END IF;

    SELECT account_id
    INTO v_account_id
    FROM transactions
    WHERE transaction_id = p_transaction_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaction not found';
    END IF;

    PERFORM 1
    FROM accounts
    WHERE account_id = v_account_id
    FOR UPDATE;

    PERFORM 1
    FROM transactions
    WHERE transaction_id = p_transaction_id
      AND operation_id IS NULL
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Transaction not found or linked to an operation';
    END IF;

    UPDATE transactions
    SET
        type = p_type,
        value = p_value,
        transaction_date = p_transaction_date
    WHERE transaction_id = p_transaction_id
      AND operation_id IS NULL;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Transaction could not be updated';
    END IF;
END;
$$;

-- ====================================================================
-- DELETE TRANSACTION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_transaction_delete(
    IN p_transaction_id UUID
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_account_id UUID;
BEGIN
    IF p_transaction_id IS NULL THEN
        RAISE EXCEPTION 'Transaction ID cannot be null';
    END IF;

    SELECT account_id
    INTO v_account_id
    FROM transactions
    WHERE transaction_id = p_transaction_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Transaction not found';
    END IF;

    PERFORM 1
    FROM accounts
    WHERE account_id = v_account_id
    FOR UPDATE;

    PERFORM 1
    FROM transactions
    WHERE transaction_id = p_transaction_id
      AND operation_id IS NULL
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Transaction not found or linked to an operation';
    END IF;

    DELETE FROM transactions
    WHERE transaction_id = p_transaction_id
      AND operation_id IS NULL;

    IF NOT FOUND THEN
        RAISE EXCEPTION
            'Transaction could not be deleted';
    END IF;
END;
$$;
