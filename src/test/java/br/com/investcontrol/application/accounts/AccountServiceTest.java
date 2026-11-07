package br.com.investcontrol.application.accounts;

import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.clients.valueobjects.ProtectedCpf;
import br.com.investcontrol.domain.clients.valueobjects.Email;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.clients.repositories.ClientRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.repositories.AccountRepository;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountServiceTest {

    private final UUID existingClient = UUID.randomUUID();
    private Account savedAccount;

    private final ClientRepository clients = new ClientRepository() {
        public UUID add(Client c) { return null; }
        public void update(Client c) { }
        public void delete(UUID id) { }
        public List<Client> findByName(Name n, Pagination p) { return List.of(); }
        public List<Client> listAll(Pagination p) { return List.of(); }
        public Optional<Client> findById(UUID id) {
            return id.equals(existingClient)
                    ? Optional.of(Client.restore(id, Name.of("Maria"), ProtectedCpf.restore("h"),
                            Email.of("m@m.com"), null))
                    : Optional.empty();
        }
    };

    private final AccountRepository accounts = new AccountRepository() {
        public UUID add(Account c) { savedAccount = c; return UUID.randomUUID(); }
        public void update(Account c) { }
        public void delete(UUID id) { }
        public Optional<Account> findById(UUID id) { return Optional.empty(); }
        public List<Account> listByClient(UUID clientId, Pagination p) { return List.of(); }
    };

    private final AccountService service = new AccountService(accounts, clients);

    @Test
    void opensAccountForExistingClient() {
        service.open(existingClient, " 0001 ");

        assertEquals("0001", savedAccount.number().value());
    }

    @Test
    void doesNotOpenAccountForMissingClient() {
        assertThrows(BusinessException.class, () -> service.open(UUID.randomUUID(), "0001"));
        assertNull(savedAccount);
    }

    @Test
    void doesNotUpdateMissingAccount() {
        assertThrows(BusinessException.class,
                () -> service.update(UUID.randomUUID(), "0002", AccountStatus.INACTIVE));
    }
}
