-- ==========================================================
-- GET OPERATION BY ID
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_get_by_id(
    p_operation_id UUID
)
RETURNS SETOF operations
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM operations
    WHERE operation_id = p_operation_id;
$$;

-- ==========================================================
-- LIST OPERATIONS BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_account(
    p_account_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF operations
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT o.*
    FROM operations o
    WHERE o.account_id = p_account_id
    ORDER BY o.operation_date DESC,
             o.created_at DESC,
             o.operation_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST OPERATIONS BY ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_asset(
    p_asset_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF operations
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT o.*
    FROM operations o
    WHERE o.asset_id = p_asset_id
    ORDER BY o.operation_date DESC,
             o.created_at DESC,
             o.operation_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST OPERATIONS BY TYPE
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_type(
    p_type CHAR(1),
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF operations
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_type IS NULL OR p_type NOT IN ('C', 'V') THEN
        RAISE EXCEPTION 'Invalid operation type';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT o.*
    FROM operations o
    WHERE o.type = p_type
    ORDER BY o.operation_date DESC,
             o.created_at DESC,
             o.operation_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST OPERATIONS BY PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_period(
    p_start_date DATE,
    p_end_date DATE,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF operations
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT o.*
    FROM operations o
    WHERE o.operation_date
              BETWEEN p_start_date AND p_end_date
    ORDER BY o.operation_date DESC,
             o.created_at DESC,
             o.operation_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- LIST OPERATIONS BY ACCOUNT AND PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_list_by_account_period(
    p_account_id UUID,
    p_start_date DATE,
    p_end_date DATE,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF operations
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
    END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
    END IF;

    RETURN QUERY
    SELECT o.*
    FROM operations o
    WHERE o.account_id = p_account_id
      AND o.operation_date
        BETWEEN p_start_date AND p_end_date
    ORDER BY o.operation_date DESC,
             o.created_at DESC,
             o.operation_id DESC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- ==========================================================
-- PAGINATION - COUNT FUNCTIONS
-- ==========================================================

-- ==========================================================
-- COUNT BY ACCOUNT
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_count_by_account(
    p_account_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM operations
    WHERE account_id = p_account_id;

    RETURN v_total;
END;
$$;

-- ==========================================================
-- COUNT BY ASSET
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_count_by_asset(
    p_asset_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM operations
    WHERE asset_id = p_asset_id;

    RETURN v_total;
END;
$$;

-- ==========================================================
-- COUNT BY TYPE
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_count_by_type(
    p_type CHAR(1)
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_type IS NULL OR p_type NOT IN ('C', 'V') THEN
        RAISE EXCEPTION 'Invalid operation type';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM operations
    WHERE type = p_type;

    RETURN v_total;
END;
$$;

-- ==========================================================
-- COUNT BY PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_count_by_period(
    p_start_date DATE,
    p_end_date DATE
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM operations
    WHERE operation_date
              BETWEEN p_start_date AND p_end_date;

    RETURN v_total;
END;
$$;

-- ==========================================================
-- COUNT BY ACCOUNT AND PERIOD
-- ==========================================================
CREATE OR REPLACE FUNCTION fn_operation_count_by_account_period(
    p_account_id UUID,
    p_start_date DATE,
    p_end_date DATE
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_start_date IS NULL OR p_end_date IS NULL
       OR p_start_date > p_end_date THEN
        RAISE EXCEPTION 'Invalid date range';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM operations
    WHERE account_id = p_account_id
      AND operation_date
        BETWEEN p_start_date AND p_end_date;

RETURN v_total;
END;
$$;
