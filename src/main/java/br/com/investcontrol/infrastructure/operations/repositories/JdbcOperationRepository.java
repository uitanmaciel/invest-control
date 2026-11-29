package br.com.investcontrol.infrastructure.operations.repositories;

import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.OperationDetail;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.operations.repositories.OperationRepository;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class JdbcOperationRepository implements OperationRepository {

    private final ConnectionFactory factory;

    public JdbcOperationRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID register(Operation operation) {
        // sp_trade_execute also writes the cash transaction and recalculates the position
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "CALL sp_trade_execute(?, ?, ?::char, ?, ?::numeric, ?::date, ?::uuid)")) {
            ps.setObject(1, operation.accountId());
            ps.setObject(2, operation.assetId());
            ps.setString(3, toDatabaseCode(operation.type()));
            ps.setInt(4, operation.quantity());
            ps.setBigDecimal(5, operation.unitPrice());
            ps.setObject(6, operation.date());
            ps.setNull(7, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<OperationDetail> listByAccount(UUID accountId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_operation_list_by_account(?, ?, ?)")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<OperationDetail> operations = new ArrayList<>();
                while (rs.next()) {
                    operations.add(map(rs));
                }
                return operations;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static OperationDetail map(ResultSet rs) throws SQLException {
        return new OperationDetail(
                rs.getObject("operation_date", LocalDate.class),
                fromDatabaseCode(rs.getString("type")),
                rs.getString("ticker"),
                rs.getInt("amount"),
                rs.getBigDecimal("price"),
                rs.getBigDecimal("total_value"));
    }

    private static String toDatabaseCode(OperationType type) {
        return switch (type) {
            case BUY -> "C";
            case SELL -> "V";
        };
    }

    private static OperationType fromDatabaseCode(String code) {
        return switch (code.trim()) {
            case "C" -> OperationType.BUY;
            case "V" -> OperationType.SELL;
            default -> throw new IllegalStateException("Unknown operation type: " + code);
        };
    }
}
