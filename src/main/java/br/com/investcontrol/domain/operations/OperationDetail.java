package br.com.investcontrol.domain.operations;

import br.com.investcontrol.domain.operations.enums.OperationType;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Read-only view of an executed buy or sell, with the asset ticker and the total value. */
public record OperationDetail(LocalDate date, OperationType type, String ticker, int quantity,
                              BigDecimal unitPrice, BigDecimal totalValue) {
}
