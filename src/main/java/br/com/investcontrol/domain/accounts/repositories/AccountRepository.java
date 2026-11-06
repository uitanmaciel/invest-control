package br.com.investcontrol.domain.accounts.repositories;

import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.accounts.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    /** Persists a new account and returns the generated id. */
    UUID add(Account account);
    void update(Account account);
    void delete(UUID id);
    Optional<Account> findById(UUID id);
    List<Account> listByClient(UUID clientId, Pagination pagination);
}
