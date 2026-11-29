package br.com.investcontrol.application.transactions;

import br.com.investcontrol.domain.accounts.repositories.AccountRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.transactions.NegativeBalance;
import br.com.investcontrol.domain.transactions.Transaction;
import br.com.investcontrol.domain.transactions.enums.TransactionType;
import br.com.investcontrol.domain.transactions.repositories.TransactionRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/** Movement use cases: only orchestrates. Rules and validations live in the domain. */
public class TransactionService {

    public static final int PAGE_SIZE = 10;

    private final TransactionRepository repository;
    private final AccountRepository accounts;

    public TransactionService(TransactionRepository repository, AccountRepository accounts) {
        this.repository = repository;
        this.accounts = accounts;
    }

    public UUID register(UUID accountId, TransactionType type, String amount) {
        Transaction transaction = Transaction.manual(accountId, type, amount);
        if (accounts.findById(accountId).isEmpty()) {
            throw new BusinessException("Conta não encontrada.");
        }
        return repository.add(transaction);
    }

    public void update(UUID id, TransactionType type, String amount) {
        Transaction transaction = find(id);
        transaction.changeTo(type, amount);
        repository.update(transaction);
    }

    public void delete(UUID id) {
        find(id).ensureManual();
        repository.delete(id);
    }

    public List<Transaction> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }

    public BigDecimal balance(UUID accountId) {
        return repository.balance(accountId);
    }

    public List<NegativeBalance> listNegativeBalances(int page) {
        return repository.listNegativeBalances(Pagination.of(page, PAGE_SIZE));
    }

    private Transaction find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Movimentação não encontrada."));
    }
}
