package br.com.investcontrol.domain.realizedresults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Read-only profit or loss of a partial or full sale. The database computes it from the operations. */
public record RealizedResult(UUID accountId, String ticker, BigDecimal costValue, BigDecimal profitLoss,
                             BigDecimal returnRate, LocalDate resultDate) {
}
