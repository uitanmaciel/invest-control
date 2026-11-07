--===================
-- GET BY CLIENTE_ID
--===================

CREATE OR REPLACE FUNCTION fn_client_get_by_id(
    p_client_id UUID
)
RETURNS SETOF clients
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM clients
    WHERE client_id = p_client_id;
$$;

--===================
-- GET BY NAME
--===================

CREATE OR REPLACE FUNCTION fn_client_get_by_name(
    p_name VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF clients
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Page must be greater than zero';
END IF;

    IF p_page_size IS NULL
       OR p_page_size < 1
       OR p_page_size > 100 THEN
        RAISE EXCEPTION 'Page size must be between 1 and 100';
END IF;

    IF p_name IS NULL OR LENGTH(TRIM(p_name)) = 0 THEN
        RAISE EXCEPTION 'Name cannot be empty';
END IF;

    RETURN QUERY
    SELECT c.*
    FROM clients c
    WHERE c.name ILIKE '%' || TRIM(p_name) || '%'
    ORDER BY c.name ASC, c.client_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

--===================
-- LIST ALL
--===================

CREATE OR REPLACE FUNCTION fn_client_list_all(
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF clients
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Page must be greater than zero';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size < 1
       OR p_page_size > 100 THEN
        RAISE EXCEPTION 'Page size must be between 1 and 100';
    END IF;

    RETURN QUERY
    SELECT c.*
    FROM clients c
    ORDER BY c.name ASC, c.client_id ASC
    LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

--==============================
-- PAGINATION - COUNT FUNCTIONS
--==============================
CREATE OR REPLACE FUNCTION fn_client_count_by_name(
    p_name VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_name IS NULL OR LENGTH(TRIM(p_name)) = 0 THEN
        RAISE EXCEPTION 'Name cannot be empty';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM clients
    WHERE name ILIKE '%' || TRIM(p_name) || '%';

    RETURN v_total;
END;
$$;