package br.com.investcontrol.domain.realizedresults;

import java.math.BigDecimal;

/** Read-only total profit or loss of an account. The return rate is a fraction: 0.10 means 10%. */
public record AccountResult(BigDecimal profitLoss, BigDecimal returnRate) {
}
