-- ====================================================================
-- CREATE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_create(
    IN p_client_id UUID,
    INOUT p_account_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    -- the number is always the next sequence value: nobody types it
    INSERT INTO accounts (client_id, number, status)
    VALUES (p_client_id, LPAD(NEXTVAL('seq_account_number')::TEXT, 6, '0'), 'ACTIVE')
    RETURNING account_id INTO p_account_id;
END;
$$;

-- ====================================================================
-- UPDATE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_update(
    IN p_account_id UUID,
    IN p_number VARCHAR(30),
    IN p_status VARCHAR(20)
)
LANGUAGE plpgsql
AS $$
BEGIN
UPDATE accounts
SET
    number = p_number,
    status = p_status,
    updated_at = CURRENT_TIMESTAMP
WHERE account_id = p_account_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Account not found: %', p_account_id;
END IF;
END;
$$;

-- ====================================================================
-- DELETE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_delete(
    IN p_account_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
DELETE FROM accounts
WHERE account_id = p_account_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Account not found: %', p_account_id;
END IF;
END;
$$;