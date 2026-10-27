-- ====================================================================
-- RECALCULATE POSITION
-- Replays all operations of the account/asset in chronological order.
-- Position amount is signed: > 0 long, < 0 short (sold without owning).
-- Operation on the same side: weighted average price.
-- Operation on the opposite side: closes up to the open amount, records
-- profit/loss in realized_results, keeps the average of the open part.
-- If it exceeds the open amount, the rest opens the opposite side at the
-- operation price. Average restarts when the position reaches zero.
-- realized_results is rebuilt for the account/asset on every call.
-- ====================================================================
CREATE OR REPLACE PROCEDURE sp_position_recalculate(
    IN p_account_id UUID,
    IN p_asset_id UUID
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_op RECORD;
    v_amount INT := 0;
    v_average DECIMAL(18,6) := 0;
    v_delta INT;
    v_closed INT;
    v_cost DECIMAL(18,6);
    v_profit DECIMAL(18,6);
BEGIN
    IF p_account_id IS NULL THEN
        RAISE EXCEPTION 'Account ID cannot be null';
    END IF;

    IF p_asset_id IS NULL THEN
        RAISE EXCEPTION 'Asset ID cannot be null';
    END IF;

    -- Serialize position changes for this account.
    PERFORM 1
    FROM accounts
    WHERE account_id = p_account_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'Account not found';
    END IF;

    DELETE FROM realized_results r
    USING operations o
    WHERE o.operation_id = r.operation_id
      AND r.account_id = p_account_id
      AND o.asset_id = p_asset_id;

    FOR v_op IN
        SELECT operation_id, operation_date, type, amount, price
        FROM operations
        WHERE account_id = p_account_id
          AND asset_id = p_asset_id
        ORDER BY operation_date ASC, created_at ASC, operation_id ASC
    LOOP
        v_delta := CASE WHEN v_op.type = 'C' THEN v_op.amount ELSE -v_op.amount END;

        IF v_amount = 0 OR SIGN(v_amount) = SIGN(v_delta) THEN
            -- Opens or increases the position.
            v_average := ROUND(
                (ABS(v_amount) * v_average + v_op.amount * v_op.price)
                / (ABS(v_amount) + v_op.amount), 6);
        ELSE
            -- Closes (fully or partially) and may flip the position.
            v_closed := LEAST(v_op.amount, ABS(v_amount));
            v_cost := v_closed * v_average;
            v_profit := CASE WHEN v_amount > 0
                             THEN v_closed * (v_op.price - v_average)
                             ELSE v_closed * (v_average - v_op.price) END;

            INSERT INTO realized_results (
                operation_id, account_id, cost_value,
                profit_loss, return_rate, result_date)
            VALUES (
                v_op.operation_id, p_account_id, ROUND(v_cost, 2),
                ROUND(v_profit, 2), ROUND(v_profit / v_cost, 4),
                v_op.operation_date);

            IF ABS(v_delta) > ABS(v_amount) THEN
                v_average := v_op.price;
            END IF;
        END IF;

        v_amount := v_amount + v_delta;
        IF v_amount = 0 THEN
            v_average := 0;
        END IF;
    END LOOP;

    IF v_amount = 0 THEN
        DELETE FROM positions
        WHERE account_id = p_account_id
          AND asset_id = p_asset_id;
        RETURN;
    END IF;

    INSERT INTO positions (account_id, asset_id, amount, average_price)
    VALUES (p_account_id, p_asset_id, v_amount, v_average)
    ON CONFLICT (account_id, asset_id) DO UPDATE
    SET amount = EXCLUDED.amount,
        average_price = EXCLUDED.average_price,
        updated_at = CURRENT_TIMESTAMP;
END;
$$;
