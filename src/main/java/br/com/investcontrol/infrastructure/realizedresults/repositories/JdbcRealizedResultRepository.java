package br.com.investcontrol.infrastructure.realizedresults.repositories;

import br.com.investcontrol.domain.realizedresults.AccountResult;
import br.com.investcontrol.domain.realizedresults.AssetResult;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.realizedresults.repositories.RealizedResultRepository;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcRealizedResultRepository implements RealizedResultRepository {

    private final ConnectionFactory factory;

    public JdbcRealizedResultRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public List<RealizedResult> listByAccount(UUID accountId, Pagination pagination) {
        // the join adds the ticker of the sold asset
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT r.account_id, a.ticker, r.cost_value, r.profit_loss, r.return_rate, r.result_date "
                             + "FROM fn_realized_result_list_by_account(?, ?, ?) r "
                             + "JOIN operations o ON o.operation_id = r.operation_id "
                             + "JOIN assets a ON a.asset_id = o.asset_id "
                             + "ORDER BY r.result_date DESC")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<RealizedResult> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(new RealizedResult(
                            rs.getObject("account_id", UUID.class),
                            rs.getString("ticker"),
                            rs.getBigDecimal("cost_value"),
                            rs.getBigDecimal("profit_loss"),
                            rs.getBigDecimal("return_rate"),
                            rs.getObject("result_date", LocalDate.class)));
                }
                return results;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<AccountResult> summaryByAccount(UUID accountId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_realized_result_summary_by_account(?)")) {
            ps.setObject(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(new AccountResult(
                                // an account without sales comes as plain 0: always show cents
                                rs.getBigDecimal("profit_loss").setScale(2, RoundingMode.HALF_UP),
                                rs.getBigDecimal("return_rate")))
                        : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<AssetResult> listByAsset(UUID accountId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_realized_result_list_by_asset(?, ?, ?)")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<AssetResult> results = new ArrayList<>();
                while (rs.next()) {
                    results.add(new AssetResult(
                            rs.getString("ticker"),
                            rs.getString("company_name"),
                            rs.getBigDecimal("cost_value"),
                            rs.getBigDecimal("profit_loss"),
                            rs.getBigDecimal("return_rate")));
                }
                return results;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }
}
