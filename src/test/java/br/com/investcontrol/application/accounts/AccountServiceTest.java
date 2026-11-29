package br.com.investcontrol.application.accounts;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.repositories.AccountRepository;
import br.com.investcontrol.domain.accounts.valueobjects.AccountNumber;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountServiceTest {

    private final UUID existingId = UUID.randomUUID();
    private AccountStatus savedStatus;
    private UUID openedFor;

    private final AccountRepository accounts = new AccountRepository() {
        public UUID add(Account a) { openedFor = a.clientId(); return UUID.randomUUID(); }
        public void update(Account a) { savedStatus = a.status(); }
        public void delete(UUID id) { }
        public Optional<Account> findById(UUID id) {
            return id.equals(existingId)
                    ? Optional.of(Account.restore(id, UUID.randomUUID(), AccountNumber.of("000001"),
                            AccountStatus.ACTIVE))
                    : Optional.empty();
        }
        public List<Account> listByClient(UUID clientId, Pagination p) { return List.of(); }
    };

    private final AccountService service = new AccountService(accounts);

    @Test
    void opensAnotherAccountForTheClient() {
        UUID client = UUID.randomUUID();

        service.open(client);

        assertEquals(client, openedFor);
    }

    @Test
    void changesStatusOfExistingAccount() {
        service.changeStatus(existingId, AccountStatus.INACTIVE);

        assertEquals(AccountStatus.INACTIVE, savedStatus);
    }

    @Test
    void doesNotDeleteMissingAccount() {
        assertThrows(BusinessException.class, () -> service.delete(UUID.randomUUID()));
    }

    @Test
    void doesNotChangeMissingAccount() {
        assertThrows(BusinessException.class,
                () -> service.changeStatus(UUID.randomUUID(), AccountStatus.INACTIVE));
    }
}
