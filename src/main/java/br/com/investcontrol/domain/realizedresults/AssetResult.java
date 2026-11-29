package br.com.investcontrol.domain.realizedresults;

import java.math.BigDecimal;

/** Read-only profit or loss of all closings of one asset. The return rate is a fraction: 0.10 means 10%. */
public record AssetResult(String ticker, String companyName, BigDecimal costValue, BigDecimal profitLoss,
                          BigDecimal returnRate) {
}
