-- GET ACCOUNT BY ID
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

-- GET ACCOUNT BY NUMBER
CREATE OR REPLACE FUNCTION fn_account_get_by_number(
    p_number VARCHAR
)
RETURNS SETOF accounts
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM accounts
    WHERE number = p_number;
$$;

-- LIST ACCOUNTS BY CLIENT
CREATE OR REPLACE FUNCTION fn_account_list_by_client(
    p_client_id UUID,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF accounts
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_client_id IS NULL THEN
        RAISE EXCEPTION 'Client ID cannot be null';
END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
END IF;

    RETURN QUERY
    SELECT a.*
    FROM accounts a
    WHERE a.client_id = p_client_id
    ORDER BY a.opened_at DESC, a.account_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- LIST ACCOUNTS BY STATUS
CREATE OR REPLACE FUNCTION fn_account_list_by_status(
    p_status VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF accounts
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_status IS NULL
       OR UPPER(TRIM(p_status))
          NOT IN ('ACTIVE', 'INACTIVE', 'CLOSED') THEN
        RAISE EXCEPTION 'Invalid account status';
END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
END IF;

    RETURN QUERY
    SELECT a.*
    FROM accounts a
    WHERE a.status = UPPER(TRIM(p_status))
    ORDER BY a.opened_at DESC, a.account_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- LIST ACCOUNTS BY CLIENT AND STATUS
CREATE OR REPLACE FUNCTION fn_account_list_by_client_status(
    p_client_id UUID,
    p_status VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF accounts
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_client_id IS NULL THEN
        RAISE EXCEPTION 'Client ID cannot be null';
END IF;

    IF p_status IS NULL
       OR UPPER(TRIM(p_status))
          NOT IN ('ACTIVE', 'INACTIVE', 'CLOSED') THEN
        RAISE EXCEPTION 'Invalid account status';
END IF;

    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
END IF;

    RETURN QUERY
    SELECT a.*
    FROM accounts a
    WHERE a.client_id = p_client_id
      AND a.status = UPPER(TRIM(p_status))
    ORDER BY a.opened_at DESC, a.account_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- PAGINATION - COUNT FUNCTIONS

-- COUNT BY CLIENT
CREATE OR REPLACE FUNCTION fn_account_count_by_client(
    p_client_id UUID
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_client_id IS NULL THEN
        RAISE EXCEPTION 'Client ID cannot be null';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM accounts
    WHERE client_id = p_client_id;

    RETURN v_total;
END;
$$;

-- COUNT BY STATUS
CREATE OR REPLACE FUNCTION fn_account_count_by_status(
    p_status VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_status IS NULL
       OR UPPER(TRIM(p_status))
          NOT IN ('ACTIVE', 'INACTIVE', 'CLOSED') THEN
        RAISE EXCEPTION 'Invalid account status';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM accounts
    WHERE status = UPPER(TRIM(p_status));

    RETURN v_total;
END;
$$;

-- COUNT BY CLIENT AND STATUS
CREATE OR REPLACE FUNCTION fn_account_count_by_client_status(
    p_client_id UUID,
    p_status VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_client_id IS NULL THEN
        RAISE EXCEPTION 'Client ID cannot be null';
END IF;

    IF p_status IS NULL
       OR UPPER(TRIM(p_status))
          NOT IN ('ACTIVE', 'INACTIVE', 'CLOSED') THEN
        RAISE EXCEPTION 'Invalid account status';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM accounts
    WHERE client_id = p_client_id
      AND status = UPPER(TRIM(p_status));

    RETURN v_total;
END;
$$;