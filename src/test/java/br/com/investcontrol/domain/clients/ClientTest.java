package br.com.investcontrol.domain.clients;

import br.com.investcontrol.domain.clients.valueobjects.ProtectedCpf;
import br.com.investcontrol.domain.clients.valueobjects.Email;
import br.com.investcontrol.domain.clients.valueobjects.Name;
import br.com.investcontrol.domain.clients.valueobjects.Phone;
import br.com.investcontrol.domain.clients.services.CpfProtector;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientTest {

    private final CpfProtector protector = cpf -> "hmac(" + cpf + ")";

    @Test
    void nameAndEmailAreRequiredAndTrimmed() {
        assertEquals("Maria", Name.of("  Maria ").value());
        assertThrows(BusinessException.class, () -> Name.of(" "));
        assertThrows(BusinessException.class, () -> Email.of(null));
    }

    @Test
    void respectsDatabaseMaxLengths() {
        assertThrows(BusinessException.class, () -> Name.of("a".repeat(101)));
        assertThrows(BusinessException.class, () -> Phone.ofNullable("1".repeat(21)));
    }

    @Test
    void blankPhoneMeansNoPhone() {
        assertNull(Phone.ofNullable("  "));
    }

    @Test
    void cpfIsRequiredAndNeverKeptInPlainText() {
        ProtectedCpf cpf = ProtectedCpf.of("123", protector);

        assertEquals("hmac(123)", cpf.value());
        assertThrows(BusinessException.class, () -> ProtectedCpf.of(" ", protector));
    }

    @Test
    void changeDetailsKeepsCpf() {
        ProtectedCpf cpf = ProtectedCpf.of("123", protector);
        Client client = Client.create(Name.of("Maria"), cpf, Email.of("m@m.com"), null);

        client.changeDetails(Name.of("Maria Silva"), Email.of("ms@m.com"), Phone.ofNullable("7199"));

        assertEquals("Maria Silva", client.name().value());
        assertTrue(client.phone().isPresent());
        assertEquals(cpf, client.cpf());
        assertFalse(client.cpf().value().contains("123 "));
    }

    @Test
    void paginationValidatesLimits() {
        assertThrows(BusinessException.class, () -> Pagination.of(0, 10));
        assertThrows(BusinessException.class, () -> Pagination.of(1, 101));
    }
}
