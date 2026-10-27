-- ====================================================================
-- POSITIONS WITH ASSET DATA AND TOTAL COST
-- ====================================================================
CREATE OR REPLACE VIEW vw_position_valued AS
SELECT
    p.position_id,
    p.account_id,
    p.asset_id,
    a.ticker,
    a.company_name,
    a.type AS asset_type,
    p.amount,
    p.average_price,
    CASE WHEN p.amount > 0 THEN 'LONG' ELSE 'SHORT' END AS side,
    ROUND(ABS(p.amount) * p.average_price, 2) AS total_cost,
    p.updated_at
FROM positions p
JOIN assets a ON a.asset_id = p.asset_id;

-- ====================================================================
-- CASH BALANCE PER ACCOUNT
-- ====================================================================
CREATE OR REPLACE VIEW vw_account_balance AS
SELECT
    ac.account_id,
    ac.number AS account_number,
    ac.status,
    c.client_id,
    c.name AS client_name,
    COALESCE(SUM(t.value), 0)::DECIMAL(18,2) AS balance
FROM accounts ac
JOIN clients c ON c.client_id = ac.client_id
LEFT JOIN transactions t ON t.account_id = ac.account_id
GROUP BY ac.account_id, ac.number, ac.status, c.client_id, c.name;

-- ====================================================================
-- PORTFOLIO SUMMARY PER ACCOUNT
-- ====================================================================
CREATE OR REPLACE VIEW vw_account_portfolio_summary AS
SELECT
    b.account_id,
    b.account_number,
    b.client_id,
    b.client_name,
    COALESCE(p.assets_count, 0) AS assets_count,
    COALESCE(p.invested_cost, 0)::DECIMAL(18,2) AS invested_cost,
    b.balance
FROM vw_account_balance b
LEFT JOIN (
    SELECT account_id,
           COUNT(*) AS assets_count,
           SUM(total_cost) AS invested_cost
    FROM vw_position_valued
    GROUP BY account_id
) p ON p.account_id = b.account_id;

-- ====================================================================
-- OPERATIONS WITH ASSET, ACCOUNT AND CLIENT DATA
-- ====================================================================
CREATE OR REPLACE VIEW vw_operation_detail AS
SELECT
    o.operation_id,
    o.account_id,
    ac.number AS account_number,
    c.client_id,
    c.name AS client_name,
    o.asset_id,
    a.ticker,
    a.company_name,
    o.type,
    o.amount,
    o.price,
    ROUND(o.amount * o.price, 2) AS total_value,
    o.operation_date,
    o.created_at
FROM operations o
JOIN accounts ac ON ac.account_id = o.account_id
JOIN clients c ON c.client_id = ac.client_id
JOIN assets a ON a.asset_id = o.asset_id;

-- ====================================================================
-- WATCHLISTS WITH ITEM COUNT
-- ====================================================================
CREATE OR REPLACE VIEW vw_watchlist_summary AS
SELECT
    w.watchlist_id,
    w.account_id,
    w.watchlist_name,
    COUNT(wi.asset_id) AS assets_count,
    w.created_at,
    w.updated_at
FROM watchlists w
LEFT JOIN watchlist_items wi ON wi.watchlist_id = w.watchlist_id
GROUP BY w.watchlist_id, w.account_id, w.watchlist_name,
         w.created_at, w.updated_at;



-- ====================================================================
-- REALIZED PROFIT/LOSS PER ACCOUNT AND ASSET (sum of all closings)
-- Return = profit / cost of the closed units.
-- ====================================================================
CREATE OR REPLACE VIEW vw_asset_profit_loss AS
SELECT
    r.account_id,
    o.asset_id,
    a.ticker,
    a.company_name,
    SUM(r.cost_value) AS cost_value,
    SUM(r.profit_loss) AS profit_loss,
    ROUND(SUM(r.profit_loss) / SUM(r.cost_value), 4) AS return_rate
FROM realized_results r
JOIN operations o ON o.operation_id = r.operation_id
JOIN assets a ON a.asset_id = o.asset_id
GROUP BY r.account_id, o.asset_id, a.ticker, a.company_name;

-- ====================================================================
-- REALIZED PROFIT/LOSS PER ACCOUNT (total)
-- ====================================================================
CREATE OR REPLACE VIEW vw_account_profit_loss AS
SELECT
    ac.account_id,
    ac.number AS account_number,
    COALESCE(SUM(r.profit_loss), 0) AS profit_loss,
    COALESCE(ROUND(SUM(r.profit_loss) / NULLIF(SUM(r.cost_value), 0), 4), 0) AS return_rate
FROM accounts ac
LEFT JOIN realized_results r ON r.account_id = ac.account_id
GROUP BY ac.account_id, ac.number;
