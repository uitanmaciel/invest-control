package br.com.investcontrol.domain.accounts;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.valueobjects.AccountNumber;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

    @Test
    void newAccountIsActive() {
        Account account = Account.open(UUID.randomUUID(), AccountNumber.of("0001"));

        assertEquals(AccountStatus.ACTIVE, account.status());
    }

    @Test
    void accountNumberIsRequiredAndLimited() {
        assertThrows(BusinessException.class, () -> AccountNumber.of(" "));
        assertThrows(BusinessException.class, () -> AccountNumber.of("1".repeat(31)));
    }

    @Test
    void updateChangesNumberAndStatus() {
        Account account = Account.open(UUID.randomUUID(), AccountNumber.of("0001"));

        account.update(AccountNumber.of("0002"), AccountStatus.CLOSED);

        assertEquals("0002", account.number().value());
        assertEquals(AccountStatus.CLOSED, account.status());
    }
}
