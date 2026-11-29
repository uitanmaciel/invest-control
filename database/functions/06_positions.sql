-- ==========================================================
-- LIST POSITIONS BY ACCOUNT, WITH ASSET DATA AND TOTAL COST
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF vw_position_valued
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_position_valued
    WHERE account_id = p_account_id
    ORDER BY ticker ASC, position_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;

-- ==========================================================
-- PORTFOLIO SUMMARY OF AN ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_position_summary_by_account(
    p_account_id UUID
)
RETURNS SETOF vw_account_portfolio_summary
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_account_portfolio_summary
    WHERE account_id = p_account_id;
$$;
