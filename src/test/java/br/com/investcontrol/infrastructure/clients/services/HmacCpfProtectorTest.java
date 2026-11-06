package br.com.investcontrol.infrastructure.clients.services;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class HmacCpfProtectorTest {

    private final HmacCpfProtector protector = new HmacCpfProtector("chave-de-teste");

    @Test
    void sameCpfWithOrWithoutFormattingGivesSameValue() {
        assertEquals(protector.protect("123.456.789-00"), protector.protect("12345678900"));
    }

    @Test
    void doesNotExposeCpfAndDependsOnKey() {
        String hmac = protector.protect("12345678900");

        assertFalse(hmac.contains("12345678900"));
        assertNotEquals(hmac, new HmacCpfProtector("outra-chave").protect("12345678900"));
    }
}
