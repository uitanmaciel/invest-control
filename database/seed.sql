-- ====================================================================
-- SEED: 15 clients with accounts, deposits, trades, withdrawals and watchlists.
-- Trades go through sp_trade_execute, so transactions, positions and
-- realized results are computed by the database, as in the application.
-- CPFs are synthetic (valid check digits, not assigned to anyone). They are stored as
-- HMAC-SHA256 with the placeholder key from .env.example, so a real CPF_HMAC_KEY
-- gives different hashes: regenerate them with the same protector if the key changes.
-- ====================================================================

-- ====================================================================
-- ASSETS
-- ====================================================================
INSERT INTO assets (ticker, company_name, type) VALUES
    ('PETR4',  'Petrobras',                 'ACAO'),
    ('VALE3',  'Vale',                      'ACAO'),
    ('ITUB4',  'Itau Unibanco',             'ACAO'),
    ('BBAS3',  'Banco do Brasil',           'ACAO'),
    ('WEGE3',  'WEG',                       'ACAO'),
    ('MGLU3',  'Magazine Luiza',            'ACAO'),
    ('ABEV3',  'Ambev',                     'ACAO'),
    ('HGLG11', 'CSHG Logistica',            'FII'),
    ('KNRI11', 'Kinea Renda Imobiliaria',   'FII'),
    ('IVVB11', 'iShares S&P 500',           'ETF');

-- ====================================================================
-- CLIENTS, ACCOUNTS, MOVEMENTS, TRADES AND WATCHLISTS
-- ====================================================================
DO $$
DECLARE
    v_names TEXT[] := ARRAY[
        'Ana Souza', 'Bruno Lima', 'Carla Mendes', 'Diego Santos', 'Elisa Ferreira',
        'Felipe Rocha', 'Gabriela Nunes', 'Henrique Alves', 'Isabela Costa', 'Joao Pereira',
        'Karen Martins', 'Lucas Barbosa', 'Mariana Dias', 'Nicolas Teixeira', 'Olivia Ramos'];
    v_cpfs TEXT[] := ARRAY[
        '1bfbef594df0e4a861f5615513dcf5e164872d8d7e5d73f8bdef26bb1124fcf2',
        '503aee2115b96fc74d502f97a477e45aa59720fa0dc05bc5e16a03f7dd3d03a2',
        '953e514ac0652e5a0bbb0f28c2ae6390c06f17db9b44ab5c1a9b0e59eaf2ccde',
        '3d14b2e7ab2b4f95d59d8cfc3c31be815aca0106436ab9f801f816da4f542ec1',
        '6b167052db1aba87f553e760cf2ad456124959caa95cb27f6418585c498572ff',
        '82ed20be15dbb1bf035089478da19ffb7381b4356715a4e5e48c496b4247fa3b',
        '5ef90b17f646864c606b128940d4d22cb07d12b5aaa3e3bf3b32b2292f5daafc',
        '886244ac9c695d6eac8feda44631c02f545a56b6a1484cf9e55573c88000cb3f',
        '705870a2c27a49ea01986c50df33987e521877ff228486c881f2858cbef9f979',
        '648811d8b0b3741b7de6ce4eaea9dec7abcf8c5fb672f9de30e8e8a1bd969485',
        '33da5a4af08fa0ec026ef1a92e609d12375f1be17d68284f5170b796d7501eee',
        'd8fb04e6bad1f65d8d88cbf926007c94441a7f094220baa80af19653c239c5bb',
        '2d6b7eb7d63006aa338b5e39a0b83218f707e9a93ebac926344420f3526fd3b9',
        'b6f81cda1dd6a14ea49157d23f285f19dccaa04df5274a0f1e5d6f3ead1edace',
        '4b02d8da6e78a8b7cf4b7e1de2f043ecc7c792142e7d69ef1973d107d8a1032f'];
    v_petr UUID := (SELECT asset_id FROM assets WHERE ticker = 'PETR4');
    v_vale UUID := (SELECT asset_id FROM assets WHERE ticker = 'VALE3');
    v_itub UUID := (SELECT asset_id FROM assets WHERE ticker = 'ITUB4');
    v_bbas UUID := (SELECT asset_id FROM assets WHERE ticker = 'BBAS3');
    v_wege UUID := (SELECT asset_id FROM assets WHERE ticker = 'WEGE3');
    v_mglu UUID := (SELECT asset_id FROM assets WHERE ticker = 'MGLU3');
    v_abev UUID := (SELECT asset_id FROM assets WHERE ticker = 'ABEV3');
    v_hglg UUID := (SELECT asset_id FROM assets WHERE ticker = 'HGLG11');
    v_knri UUID := (SELECT asset_id FROM assets WHERE ticker = 'KNRI11');
    v_ivvb UUID := (SELECT asset_id FROM assets WHERE ticker = 'IVVB11');
    v_client UUID;
    v_account UUID;
    v_watchlist UUID;
    v_operation UUID;
    v_transaction UUID;
    i INT;
BEGIN
    FOR i IN 1..15 LOOP
        CALL sp_client_create(
            v_names[i],
            v_cpfs[i],
            lower(replace(v_names[i], ' ', '.')) || '@exemplo.com.br',
            '(71) 9' || lpad(i::text, 4, '0') || '-' || lpad(i::text, 4, '0'),
            v_client);

        -- sp_client_create already opened the account
        SELECT account_id INTO v_account FROM accounts WHERE client_id = v_client;

        -- deposit first, so the trades below have cash
        CALL sp_transaction_create(v_account, NULL, 'C', 50000 + i * 1000, NULL, v_transaction);

        CALL sp_trade_execute(v_account, v_petr, 'C', 100 + i, 35.50, DATE '2026-02-02', v_operation);
        CALL sp_trade_execute(v_account, v_vale, 'C', 50, 62.10, DATE '2026-02-03', v_operation);
        CALL sp_trade_execute(v_account, v_itub, 'C', 200, 33.20, DATE '2026-02-10', v_operation);

        IF i % 2 = 0 THEN
            CALL sp_trade_execute(v_account, v_bbas, 'C', 100, 27.30, DATE '2026-02-12', v_operation);
            CALL sp_trade_execute(v_account, v_petr, 'V', 40, 41.00, DATE '2026-03-15', v_operation);
        END IF;

        IF i % 3 = 0 THEN
            CALL sp_trade_execute(v_account, v_wege, 'C', 30, 48.90, DATE '2026-02-15', v_operation);
            CALL sp_trade_execute(v_account, v_wege, 'V', 30, 52.00, DATE '2026-04-01', v_operation);
        END IF;

        IF i % 4 = 0 THEN
            CALL sp_trade_execute(v_account, v_hglg, 'C', 20, 165.00, DATE '2026-02-18', v_operation);
        END IF;

        IF i % 5 = 0 THEN
            CALL sp_trade_execute(v_account, v_ivvb, 'C', 10, 320.00, DATE '2026-02-20', v_operation);
            -- withdrawal: debits are stored negative
            CALL sp_transaction_create(v_account, NULL, 'D', -1500.00, NULL, v_transaction);
        END IF;

        IF i % 7 = 0 THEN
            CALL sp_trade_execute(v_account, v_vale, 'V', 50, 58.00, DATE '2026-03-20', v_operation);
        END IF;

        CALL sp_watchlist_create(v_account, 'Favoritos', v_watchlist);
        CALL sp_watchlist_item_create(v_watchlist, v_mglu);
        CALL sp_watchlist_item_create(v_watchlist, v_abev);

        IF i % 2 = 1 THEN
            CALL sp_watchlist_create(v_account, 'Dividendos', v_watchlist);
            CALL sp_watchlist_item_create(v_watchlist, v_hglg);
            CALL sp_watchlist_item_create(v_watchlist, v_knri);
        END IF;
    END LOOP;
END $$;
