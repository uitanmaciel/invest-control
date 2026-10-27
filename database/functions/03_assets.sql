-- GET ASSET BY ID
CREATE OR REPLACE FUNCTION fn_asset_get_by_id(
    p_asset_id UUID
)
RETURNS SETOF assets
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM assets
    WHERE asset_id = p_asset_id;
$$;

-- GET ASSET BY TICKER
CREATE OR REPLACE FUNCTION fn_asset_get_by_ticker(
    p_ticker VARCHAR
)
RETURNS SETOF assets
LANGUAGE sql
STABLE
AS $$
    SELECT *
    FROM assets
    WHERE ticker = UPPER(TRIM(p_ticker));
$$;

-- GET ASSETS BY COMPANY NAME
CREATE OR REPLACE FUNCTION fn_asset_get_by_company_name(
    p_company_name VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_company_name IS NULL
       OR LENGTH(TRIM(p_company_name)) = 0 THEN
        RAISE EXCEPTION 'Company name cannot be empty';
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
    FROM assets a
    WHERE a.company_name ILIKE
                '%' || TRIM(p_company_name) || '%'
    ORDER BY a.company_name ASC,
        a.ticker ASC,
        a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- LIST ASSETS BY TYPE
CREATE OR REPLACE FUNCTION fn_asset_list_by_type(
    p_type VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_type IS NULL OR LENGTH(TRIM(p_type)) = 0 THEN
        RAISE EXCEPTION 'Asset type cannot be empty';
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
    FROM assets a
    WHERE a.type = UPPER(TRIM(p_type))
    ORDER BY a.ticker ASC, a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- LIST ALL ASSETS
CREATE OR REPLACE FUNCTION fn_asset_list_all(
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_page IS NULL OR p_page < 1 THEN
        RAISE EXCEPTION 'Invalid page';
END IF;

    IF p_page_size IS NULL
       OR p_page_size NOT BETWEEN 1 AND 100 THEN
        RAISE EXCEPTION 'Invalid page size';
END IF;

    RETURN QUERY
    SELECT a.*
    FROM assets a
    ORDER BY a.ticker ASC, a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- PAGINATION - COUNT ASSETS

-- COUNT ALL
CREATE OR REPLACE FUNCTION fn_asset_count_all()
RETURNS BIGINT
LANGUAGE sql
STABLE
AS $$
    SELECT COUNT(*) FROM assets;
$$;

-- COUNT BY TYPE
CREATE OR REPLACE FUNCTION fn_asset_count_by_type(
    p_type VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_type IS NULL OR LENGTH(TRIM(p_type)) = 0 THEN
        RAISE EXCEPTION 'Asset type cannot be empty';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM assets
    WHERE type = UPPER(TRIM(p_type));

    RETURN v_total;
END;
$$;

-- COUNT BY COMPANY NAME
CREATE OR REPLACE FUNCTION fn_asset_count_by_company_name(
    p_company_name VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_company_name IS NULL
       OR LENGTH(TRIM(p_company_name)) = 0 THEN
        RAISE EXCEPTION 'Company name cannot be empty';
END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM assets
    WHERE company_name ILIKE
            '%' || TRIM(p_company_name) || '%';

    RETURN v_total;
END;
$$;

-- SEARCH ASSETS BY TICKER OR COMPANY NAME (pg_trgm, typo tolerant)
CREATE OR REPLACE FUNCTION fn_asset_search(
    p_search VARCHAR,
    p_page INTEGER DEFAULT 1,
    p_page_size INTEGER DEFAULT 10
)
RETURNS SETOF assets
LANGUAGE plpgsql
STABLE
AS $$
BEGIN
    IF p_search IS NULL OR LENGTH(TRIM(p_search)) = 0 THEN
        RAISE EXCEPTION 'Search term cannot be empty';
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
    FROM assets a
    WHERE a.company_name % TRIM(p_search)
       OR a.ticker % UPPER(TRIM(p_search))
    ORDER BY GREATEST(similarity(a.company_name, TRIM(p_search)),
                      similarity(a.ticker, UPPER(TRIM(p_search)))) DESC,
             a.ticker ASC, a.asset_id ASC
        LIMIT p_page_size
    OFFSET ((p_page::BIGINT - 1) * p_page_size);
END;
$$;

-- COUNT SEARCH
CREATE OR REPLACE FUNCTION fn_asset_count_search(
    p_search VARCHAR
)
RETURNS BIGINT
LANGUAGE plpgsql
STABLE
AS $$
DECLARE
    v_total BIGINT;
BEGIN
    IF p_search IS NULL OR LENGTH(TRIM(p_search)) = 0 THEN
        RAISE EXCEPTION 'Search term cannot be empty';
    END IF;

    SELECT COUNT(*)
    INTO v_total
    FROM assets
    WHERE company_name % TRIM(p_search)
       OR ticker % UPPER(TRIM(p_search));

    RETURN v_total;
END;
$$;
