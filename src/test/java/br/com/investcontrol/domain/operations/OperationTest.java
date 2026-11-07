package br.com.investcontrol.domain.operations;

import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationTest {

    @Test
    void acceptsCommaDecimalAndBrazilianDate() {
        Operation op = Operation.register(UUID.randomUUID(), UUID.randomUUID(), OperationType.BUY,
                "10", "35,50", "01/02/2026");

        assertEquals(0, new BigDecimal("35.50").compareTo(op.unitPrice()));
        assertEquals("2026-02-01", op.date().toString());
    }

    @Test
    void rejectsZeroQuantity() {
        assertThrows(BusinessException.class, () -> Operation.register(UUID.randomUUID(), UUID.randomUUID(),
                OperationType.SELL, "0", "10", "01/02/2026"));
    }

    @Test
    void rejectsPriceWithMoreThanSixDecimals() {
        assertThrows(BusinessException.class, () -> Operation.register(UUID.randomUUID(), UUID.randomUUID(),
                OperationType.BUY, "1", "1.1234567", "01/02/2026"));
    }

    @Test
    void rejectsInvalidDate() {
        assertThrows(BusinessException.class, () -> Operation.register(UUID.randomUUID(), UUID.randomUUID(),
                OperationType.BUY, "1", "10", "31/02/2026"));
    }
}
