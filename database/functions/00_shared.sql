-- ==========================================================
-- ROWS TO SKIP FOR A PAGE (pages start at 1)
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_page_offset(
    p_page INTEGER,
    p_page_size INTEGER
)
RETURNS BIGINT
LANGUAGE sql
IMMUTABLE
AS $$
    SELECT (p_page::BIGINT - 1) * p_page_size;
$$;
