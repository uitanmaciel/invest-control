package br.com.investcontrol.domain.transactions;

import java.math.BigDecimal;

/** Read-only view of an account whose movements add up to less than zero. The database computes it. */
public record NegativeBalance(String accountNumber, String clientName, BigDecimal balance) {
}
