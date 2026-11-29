package br.com.investcontrol.infrastructure.transactions.repositories;

import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.transactions.NegativeBalance;
import br.com.investcontrol.domain.transactions.Transaction;
import br.com.investcontrol.domain.transactions.enums.TransactionType;
import br.com.investcontrol.domain.transactions.repositories.TransactionRepository;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcTransactionRepository implements TransactionRepository {

    private final ConnectionFactory factory;

    public JdbcTransactionRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID add(Transaction transaction) {
        // null date: the procedure uses the current time
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "CALL sp_transaction_create(?, ?::uuid, ?::char, ?::numeric, ?::timestamptz, ?::uuid)")) {
            ps.setObject(1, transaction.accountId());
            ps.setNull(2, Types.NULL);
            ps.setString(3, toDatabaseCode(transaction.type()));
            ps.setBigDecimal(4, transaction.value());
            ps.setNull(5, Types.NULL);
            ps.setNull(6, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void update(Transaction transaction) {
        // the date is sent back unchanged: the column does not accept null
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "CALL sp_transaction_update(?, ?::char, ?::numeric, ?::timestamptz)")) {
            ps.setObject(1, transaction.id());
            ps.setString(2, toDatabaseCode(transaction.type()));
            ps.setBigDecimal(3, transaction.value());
            ps.setObject(4, transaction.date());
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void delete(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_transaction_delete(?)")) {
            ps.setObject(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_transaction_get_by_id(?)")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<Transaction> listByAccount(UUID accountId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_transaction_list_by_account(?, ?, ?)")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Transaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    transactions.add(map(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public BigDecimal balance(UUID accountId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT fn_transaction_balance_by_account(?)")) {
            ps.setObject(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<NegativeBalance> listNegativeBalances(Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_transaction_list_negative_balances(?, ?)")) {
            ps.setInt(1, pagination.page());
            ps.setInt(2, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<NegativeBalance> balances = new ArrayList<>();
                while (rs.next()) {
                    balances.add(new NegativeBalance(
                            rs.getString("account_number"),
                            rs.getString("client_name"),
                            rs.getBigDecimal("balance")));
                }
                return balances;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static Transaction map(ResultSet rs) throws SQLException {
        return Transaction.restore(
                rs.getObject("transaction_id", UUID.class),
                rs.getObject("account_id", UUID.class),
                rs.getObject("operation_id", UUID.class),
                fromDatabaseCode(rs.getString("type")),
                rs.getBigDecimal("value"),
                rs.getObject("transaction_date", OffsetDateTime.class));
    }

    private static String toDatabaseCode(TransactionType type) {
        return switch (type) {
            case CREDIT -> "C";
            case DEBIT -> "D";
        };
    }

    private static TransactionType fromDatabaseCode(String code) {
        return switch (code.trim()) {
            case "C" -> TransactionType.CREDIT;
            case "D" -> TransactionType.DEBIT;
            default -> throw new IllegalStateException("Unknown transaction type: " + code);
        };
    }
}
