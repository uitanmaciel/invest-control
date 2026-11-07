package br.com.investcontrol.infrastructure.shared.database;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

import java.sql.SQLException;
import java.util.Map;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Turns database errors into messages the user can act on. Table, constraint and procedure names
 * stay in the log file only: they are mapped here and never shown.
 */
public final class DatabaseErrorTranslator {

    private static final Logger LOG = Logger.getLogger("investcontrol");

    private static final String GENERIC = "Erro inesperado. Veja os detalhes no arquivo investcontrol.log.";

    private static final Map<String, String> DUPLICATE_MESSAGES = Map.of(
            "uq_clients_cpf", "Já existe um cliente com este CPF.",
            "uq_clients_email", "Já existe um cliente com este e-mail.",
            "uq_assets_ticker", "Já existe um ativo com este ticker.",
            "uq_watchlists_account_name", "Já existe uma lista com este nome nesta conta.",
            "pk_watchlist_items", "Este ativo já está nesta lista.",
            "uq_positions_account_asset", "Já existe uma posição para este ativo nesta conta.",
            "up_transaction_operation", "Esta operação já tem uma movimentação.");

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
        ServerErrorMessage server = e instanceof PSQLException p ? p.getServerErrorMessage() : null;
        String state = String.valueOf(e.getSQLState());
        return new BusinessException(switch (state) {
            case "23505" -> duplicateMessage(server);
            case "23503" -> "Não é possível excluir: existem dados ligados a este item, como contas, operações ou listas.";
            case "23502", "23514", "22001", "22003", "22P02" -> "Dados inválidos. Confira as informações informadas.";
            case "P0001" -> procedureMessage(server);
            case "08000", "08001", "08003", "08004", "08006", "08007", "08P01" ->
                    "Não foi possível conectar ao banco de dados. Verifique se ele está em execução.";
            default -> GENERIC;
        });
    }

    private static String duplicateMessage(ServerErrorMessage server) {
        String constraint = server == null ? null : server.getConstraint();
        return DUPLICATE_MESSAGES.getOrDefault(constraint, "Já existe um registro com esses dados.");
    }

    /** Messages raised by our own procedures: matched by meaning, never shown as written. */
    private static String procedureMessage(ServerErrorMessage server) {
        String text = server == null || server.getMessage() == null ? "" : server.getMessage().toLowerCase();
        if (text.contains("linked to an operation")) {
            return "Movimentação vinculada a operação não pode ser alterada ou excluída.";
        }
        if (text.contains("processed operation")) {
            return "Operação já processada não pode ser alterada ou excluída.";
        }
        if (text.contains("not found")) {
            return "Registro não encontrado.";
        }
        return "Dados inválidos. Confira as informações informadas.";
    }
}
