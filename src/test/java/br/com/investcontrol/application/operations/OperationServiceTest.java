package br.com.investcontrol.application.operations;

import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.repositories.AccountRepository;
import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.OperationDetail;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.operations.repositories.OperationRepository;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationServiceTest {

    private int registrations;

    private final OperationRepository operations = new OperationRepository() {
        public UUID register(Operation o) { registrations++; return UUID.randomUUID(); }
        public List<OperationDetail> listByAccount(UUID accountId, Pagination p) { return List.of(); }
    };

    private final AccountRepository noAccounts = new AccountRepository() {
        public UUID add(Account a) { return UUID.randomUUID(); }
        public void update(Account a) { }
        public void delete(UUID id) { }
        public Optional<Account> findById(UUID id) { return Optional.empty(); }
        public List<Account> listByClient(UUID clientId, Pagination p) { return List.of(); }
    };

    private final OperationService service = new OperationService(operations, noAccounts);

    @Test
    void doesNotTradeOnMissingAccount() {
        assertThrows(BusinessException.class, () -> service.register(UUID.randomUUID(), UUID.randomUUID(),
                OperationType.BUY, "1", "10", "01/02/2026"));
        assertEquals(0, registrations);
    }
}
