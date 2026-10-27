-- ====================================================================
-- CREATE CLIENT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_client_create(
       IN p_name VARCHAR(100),
       IN p_cpf VARCHAR(255),
       IN p_email VARCHAR(100),
       IN p_phone VARCHAR(20),
       INOUT p_client_id UUID DEFAULT NULL
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO clients(name, cpf, email, phone)
    VALUES(p_name, p_cpf, p_email, p_phone)
    RETURNING client_id INTO p_client_id;
END;
$$;

-- ====================================================================
-- UPDATE CLIENT
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_client_update(
    IN p_client_id UUID,
    IN p_name VARCHAR(100),
    IN p_email VARCHAR(100),
    IN p_phone VARCHAR(20)
)
LANGUAGE plpgsql
AS $$
BEGIN
UPDATE clients
SET
    name = p_name,
    email = p_email,
    phone = p_phone,
    updated_at = CURRENT_TIMESTAMP
WHERE client_id = p_client_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Client not found: %', p_client_id;
END IF;
END;
$$;

-- ====================================================================
-- DELETE CLIENT
-- ====================================================================

CREATE OR REPLACE PROCEDURE sp_client_delete(
    IN p_client_id UUID
)
LANGUAGE plpgsql
AS $$
BEGIN
DELETE FROM clients
WHERE client_id = p_client_id;

IF NOT FOUND THEN
        RAISE EXCEPTION
            'Client not found: %', p_client_id;
END IF;
END;
$$;

