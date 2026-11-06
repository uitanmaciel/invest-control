package br.com.investcontrol.application.accounts;

import br.com.investcontrol.domain.clients.repositories.ClientRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.valueobjects.AccountNumber;
import br.com.investcontrol.domain.accounts.repositories.AccountRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Account use cases: only orchestrates. Rules and validations live in the domain. */
public class AccountService {

    public static final int PAGE_SIZE = 10;

    private final AccountRepository repository;
    private final ClientRepository clientRepository;

    public AccountService(AccountRepository repository, ClientRepository clientRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
    }

    public UUID open(UUID clientId, String number) {
        Account account = Account.open(clientId, AccountNumber.of(number));
        if (clientRepository.findById(clientId).isEmpty()) {
            throw new BusinessException("Cliente não encontrado.");
        }
        return repository.add(account);
    }

    public void update(UUID id, String number, AccountStatus status) {
        Account account = repository.findById(id)
                .orElseThrow(() -> new BusinessException("Conta não encontrada."));
        account.update(AccountNumber.of(number), status);
        repository.update(account);
    }

    public void delete(UUID id) {
        repository.delete(id);
    }

    public Optional<Account> findById(UUID id) {
        return repository.findById(id);
    }

    public List<Account> listByClient(UUID clientId, int page) {
        return repository.listByClient(clientId, Pagination.of(page, PAGE_SIZE));
    }
}
