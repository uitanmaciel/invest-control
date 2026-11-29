-- ==========================================================
-- GET CLIENT BY ID
-- ==========================================================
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

-- ==========================================================
-- GET CLIENTS BY NAME
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_client_get_by_name(
    p_name VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF clients
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM clients
    WHERE name ILIKE '%' || p_name || '%'
    ORDER BY name ASC, client_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;

-- ==========================================================
-- LIST ALL CLIENTS
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_client_list_all(
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF clients
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM clients
    ORDER BY name ASC, client_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
