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
    void accountNumberIsRequiredAndLimited() {
        assertThrows(BusinessException.class, () -> AccountNumber.of(" "));
        assertThrows(BusinessException.class, () -> AccountNumber.of("1".repeat(31)));
    }

    @Test
    void changeStatusKeepsNumber() {
        Account account = Account.restore(UUID.randomUUID(), UUID.randomUUID(),
                AccountNumber.of("000001"), AccountStatus.ACTIVE);

        account.changeStatus(AccountStatus.CLOSED);

        assertEquals("000001", account.number().value());
        assertEquals(AccountStatus.CLOSED, account.status());
    }
}
