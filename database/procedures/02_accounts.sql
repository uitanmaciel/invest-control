-- ====================================================================
-- CREATE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_create(
    IN p_client_id UUID,
    INOUT p_account_id UUID DEFAULT NULL
)
LANGUAGE sql
AS $$
    -- the number is always the next sequence value: nobody types it
    INSERT INTO accounts (client_id, number, status)
    VALUES (p_client_id, LPAD(NEXTVAL('seq_account_number')::TEXT, 6, '0'), 'ACTIVE')
    RETURNING account_id;
$$;

-- ====================================================================
-- UPDATE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_update(
    IN p_account_id UUID,
    IN p_number VARCHAR(30),
    IN p_status VARCHAR(20)
)
LANGUAGE sql
AS $$
    UPDATE accounts
    SET
        number = p_number,
        status = p_status,
        updated_at = CURRENT_TIMESTAMP
    WHERE account_id = p_account_id;
$$;

-- ====================================================================
-- DELETE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_delete(
    IN p_account_id UUID
)
LANGUAGE sql
AS $$
    DELETE FROM accounts
    WHERE account_id = p_account_id;
$$;
