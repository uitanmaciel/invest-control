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
    void internalErrorDoesNotLeakDatabaseDetails() {
        String message = DatabaseErrorTranslator.translate(
                new SQLException("relation \"clients\" does not exist", "42P01")).getMessage();

        assertFalse(message.contains("clients"));
        assertFalse(message.contains("42P01"));
        assertTrue(message.contains("investcontrol.log"));
    }

    @Test
    void procedureErrorWithoutDetailsIsAnInvalidData() {
        String message = DatabaseErrorTranslator.translate(new SQLException("boom", "P0001")).getMessage();

        assertTrue(message.startsWith("Dados inválidos"));
    }
}
