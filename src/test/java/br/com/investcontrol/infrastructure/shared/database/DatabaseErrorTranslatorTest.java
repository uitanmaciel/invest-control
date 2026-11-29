package br.com.investcontrol.infrastructure.shared.database;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseErrorTranslatorTest {

    @Test
    void connectionFailureTellsUserToCheckDatabase() {
        String message = DatabaseErrorTranslator.translate(new SQLException("refused", "08001")).getMessage();

        assertTrue(message.contains("conectar ao banco"));
    }

    @Test
    void deletingItemWithLinkedDataExplainsWhy() {
        for (String state : new String[] {"23001", "23503"}) {
            String message = DatabaseErrorTranslator.translate(new SQLException("restrict", state)).getMessage();

            assertTrue(message.startsWith("Não é possível excluir"), state);
        }
    }

    @Test
    void internalErrorDoesNotLeakDatabaseDetails() {
        String message = DatabaseErrorTranslator.translate(
                new SQLException("relation \"clients\" does not exist", "42P01")).getMessage();

        assertFalse(message.contains("clients"));
        assertFalse(message.contains("42P01"));
        assertTrue(message.contains("investcontrol.log"));
    }
}
