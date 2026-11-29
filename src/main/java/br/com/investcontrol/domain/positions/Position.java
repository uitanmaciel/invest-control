package br.com.investcontrol.domain.positions;

import br.com.investcontrol.domain.positions.enums.PositionSide;

import java.math.BigDecimal;

/** Read-only view of an asset held in an account. Positions are recalculated by the database, never edited. */
public record Position(String ticker, PositionSide side, int amount, BigDecimal averagePrice, BigDecimal totalCost) {
}
