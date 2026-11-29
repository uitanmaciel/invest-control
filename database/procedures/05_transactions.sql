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
LANGUAGE sql
AS $$
    INSERT INTO transactions (account_id, operation_id, type, value, transaction_date)
    VALUES (p_account_id, p_operation_id, p_type, p_value,
            COALESCE(p_transaction_date, CURRENT_TIMESTAMP))
    RETURNING transaction_id;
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
LANGUAGE sql
AS $$
    UPDATE transactions
    SET
        type = p_type,
        value = p_value,
        transaction_date = p_transaction_date
    WHERE transaction_id = p_transaction_id;
$$;

-- ====================================================================
-- DELETE TRANSACTION
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_transaction_delete(
    IN p_transaction_id UUID
)
LANGUAGE sql
AS $$
    DELETE FROM transactions
    WHERE transaction_id = p_transaction_id;
$$;
