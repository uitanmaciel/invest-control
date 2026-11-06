package br.com.investcontrol.infrastructure.accounts.repositories;

import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;
import br.com.investcontrol.domain.accounts.valueobjects.AccountNumber;
import br.com.investcontrol.domain.accounts.repositories.AccountRepository;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcAccountRepository implements AccountRepository {

    private final ConnectionFactory factory;

    public JdbcAccountRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID add(Account account) {
        // null opening date: the procedure uses the current time
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "CALL sp_account_create(?, ?, ?, ?::timestamptz, ?::uuid)")) {
            ps.setObject(1, account.clientId());
            ps.setString(2, account.number().value());
            ps.setString(3, toDatabaseCode(account.status()));
            ps.setNull(4, Types.NULL);
            ps.setNull(5, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void update(Account account) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_account_update(?, ?, ?)")) {
            ps.setObject(1, account.id());
            ps.setString(2, account.number().value());
            ps.setString(3, toDatabaseCode(account.status()));
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void delete(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_account_delete(?)")) {
            ps.setObject(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Account> findById(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_account_get_by_id(?)")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<Account> listByClient(UUID clientId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_account_list_by_client(?, ?, ?)")) {
            ps.setObject(1, clientId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Account> accounts = new ArrayList<>();
                while (rs.next()) {
                    accounts.add(map(rs));
                }
                return accounts;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static Account map(ResultSet rs) throws SQLException {
        return Account.restore(
                rs.getObject("account_id", UUID.class),
                rs.getObject("client_id", UUID.class),
                AccountNumber.of(rs.getString("number")),
                fromDatabaseCode(rs.getString("status")));
    }

    private static String toDatabaseCode(AccountStatus status) {
        return switch (status) {
            case ACTIVE -> "ACTIVE";
            case INACTIVE -> "INACTIVE";
            case CLOSED -> "CLOSED";
        };
    }

    private static AccountStatus fromDatabaseCode(String code) {
        return switch (code) {
            case "ACTIVE" -> AccountStatus.ACTIVE;
            case "INACTIVE" -> AccountStatus.INACTIVE;
            case "CLOSED" -> AccountStatus.CLOSED;
            default -> throw new IllegalStateException("Unknown account status: " + code);
        };
    }
}
