-- ==========================================================
-- LIST REALIZED RESULTS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF realized_results
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM realized_results
    WHERE account_id = p_account_id
    ORDER BY result_date DESC, result_id DESC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;

-- ==========================================================
-- TOTAL PROFIT/LOSS AND RETURN OF AN ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_summary_by_account(
    p_account_id UUID
)
RETURNS SETOF vw_account_profit_loss
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_account_profit_loss
    WHERE account_id = p_account_id;
$$;

-- ==========================================================
-- PROFIT/LOSS OF AN ACCOUNT, GROUPED BY ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_realized_result_list_by_asset(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF vw_asset_profit_loss
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM vw_asset_profit_loss
    WHERE account_id = p_account_id
    ORDER BY ticker ASC, asset_id ASC
    LIMIT p_page_size
    OFFSET fn_page_offset(p_page, p_page_size);
$$;
