package br.com.investcontrol.infrastructure.positions.repositories;

import br.com.investcontrol.domain.positions.Position;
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
import java.util.UUID;

public class JdbcPositionRepository implements PositionRepository {

    private final ConnectionFactory factory;

    public JdbcPositionRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public List<Position> listByAccount(UUID accountId, Pagination pagination) {
        // the join adds the ticker, so the screen does not need one query per asset
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT p.account_id, p.asset_id, a.ticker, p.amount, p.average_price "
                             + "FROM fn_position_list_by_account(?, ?, ?) p "
                             + "JOIN assets a ON a.asset_id = p.asset_id "
                             + "ORDER BY a.ticker")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Position> positions = new ArrayList<>();
                while (rs.next()) {
                    positions.add(new Position(
                            rs.getObject("account_id", UUID.class),
                            rs.getObject("asset_id", UUID.class),
                            rs.getString("ticker"),
                            rs.getInt("amount"),
                            rs.getBigDecimal("average_price")));
                }
                return positions;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }
}
