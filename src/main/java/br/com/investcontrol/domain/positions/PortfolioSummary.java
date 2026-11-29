package br.com.investcontrol.domain.positions;

import java.math.BigDecimal;

/** Read-only totals of an account: assets held, what they cost and the cash balance. */
public record PortfolioSummary(int assetsCount, BigDecimal investedCost, BigDecimal balance) {
}
