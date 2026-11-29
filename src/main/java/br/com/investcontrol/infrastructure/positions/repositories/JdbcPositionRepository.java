package br.com.investcontrol.infrastructure.positions.repositories;

import br.com.investcontrol.domain.positions.PortfolioSummary;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.positions.enums.PositionSide;
import br.com.investcontrol.domain.positions.repositories.PositionRepository;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcPositionRepository implements PositionRepository {

    private final ConnectionFactory factory;

    public JdbcPositionRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public List<Position> listByAccount(UUID accountId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_position_list_by_account(?, ?, ?)")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Position> positions = new ArrayList<>();
                while (rs.next()) {
                    positions.add(new Position(
                            rs.getString("ticker"),
                            fromDatabaseCode(rs.getString("side")),
                            rs.getInt("amount"),
                            rs.getBigDecimal("average_price"),
                            rs.getBigDecimal("total_cost")));
                }
                return positions;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<PortfolioSummary> summaryByAccount(UUID accountId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_position_summary_by_account(?)")) {
            ps.setObject(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new PortfolioSummary(
                                rs.getInt("assets_count"),
                                rs.getBigDecimal("invested_cost"),
                                rs.getBigDecimal("balance")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static PositionSide fromDatabaseCode(String code) {
        return switch (code) {
            case "LONG" -> PositionSide.LONG;
            case "SHORT" -> PositionSide.SHORT;
            default -> throw new IllegalStateException("Unknown position side: " + code);
        };
    }
}
