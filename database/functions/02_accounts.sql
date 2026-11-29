-- ==========================================================
-- GET ACCOUNT BY ID
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_account_get_by_id(
    p_account_id UUID
)
RETURNS SETOF accounts
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM accounts
    WHERE account_id = p_account_id;
$$;

-- ==========================================================
-- LIST ACCOUNTS BY CLIENT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_account_list_by_client(
    p_client_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF accounts
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM accounts
    WHERE client_id = p_client_id
    ORDER BY opened_at DESC, account_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
