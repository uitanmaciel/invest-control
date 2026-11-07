package br.com.investcontrol.domain.positions;

import java.math.BigDecimal;
import java.util.UUID;

/** Read-only view of an asset held in an account. Positions are recalculated by the database, never edited. */
public record Position(UUID accountId, UUID assetId, String ticker, int amount, BigDecimal averagePrice) {
}
