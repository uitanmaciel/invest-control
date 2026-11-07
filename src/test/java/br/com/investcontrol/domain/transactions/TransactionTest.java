package br.com.investcontrol.domain.transactions;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.transactions.enums.TransactionType;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransactionTest {

    @Test
    void withdrawalIsStoredNegative() {
        Transaction withdrawal = Transaction.manual(UUID.randomUUID(), TransactionType.DEBIT, "150,50");

        assertEquals(0, new BigDecimal("-150.50").compareTo(withdrawal.value()));
    }

    @Test
    void linkedTransactionCannotBeChanged() {
        Transaction linked = Transaction.restore(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                TransactionType.DEBIT, new BigDecimal("-100.00"), OffsetDateTime.now());

        assertThrows(BusinessException.class, () -> linked.changeTo(TransactionType.CREDIT, "10"));
    }
}
