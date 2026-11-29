-- ==========================================================
-- LIST OPERATIONS BY ACCOUNT, WITH ASSET DATA AND TOTAL VALUE
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF vw_operation_detail
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_operation_detail
    WHERE account_id = p_account_id
    ORDER BY operation_date DESC, created_at DESC, operation_id DESC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
