package br.com.investcontrol.domain.transactions.repositories;

import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.transactions.NegativeBalance;
import br.com.investcontrol.domain.transactions.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    /** Persists a new manual movement and returns the generated id. */
    UUID add(Transaction transaction);
    void update(Transaction transaction);
    void delete(UUID id);
    Optional<Transaction> findById(UUID id);
    List<Transaction> listByAccount(UUID accountId, Pagination pagination);
    BigDecimal balance(UUID accountId);
    List<NegativeBalance> listNegativeBalances(Pagination pagination);
}
