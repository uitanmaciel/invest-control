-- ====================================================================
-- CREATE ACCOUNT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_account_create(
    IN p_client_id UUID,
    IN p_number VARCHAR(30),
    IN p_status VARCHAR(20),
    IN p_opened_at TIMESTAMPTZ,
    INOUT p_account_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO accounts (client_id, number, status, opened_at)
    VALUES (p_client_id, p_number, COALESCE(p_status, 'ACTIVE'), COALESCE(p_opened_at, CURRENT_TIMESTAMP))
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