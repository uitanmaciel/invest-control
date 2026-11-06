package br.com.investcontrol.infrastructure.shared.database;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import java.sql.SQLException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class DatabaseErrorTranslator {

    private static final Logger LOG = Logger.getLogger("investcontrol");

    private DatabaseErrorTranslator() { }

    public static void configureLog() {
        LOG.setUseParentHandlers(false);
        try {
            FileHandler file = new FileHandler("investcontrol.log", true);
            file.setFormatter(new SimpleFormatter());
            LOG.addHandler(file);
        } catch (java.io.IOException e) {
            // without a log file the error is discarded: better than exposing it to the user
        }
    }

    public static BusinessException translate(SQLException e) {
        LOG.log(Level.SEVERE, "Database error, SQLState=" + e.getSQLState(), e);
        return switch (String.valueOf(e.getSQLState())) {
            case "23505" -> new BusinessException("Já existe um registro com esses dados (CPF, e-mail ou número da conta).");
            case "23503" -> new BusinessException("Existem registros vinculados a este item.");
            case "P0001" -> new BusinessException("Registro não encontrado.");
            default -> new BusinessException("Não foi possível concluir a operação. Tente novamente mais tarde.");
        };
    }
}
