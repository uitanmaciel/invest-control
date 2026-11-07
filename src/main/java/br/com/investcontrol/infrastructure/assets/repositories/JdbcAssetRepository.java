package br.com.investcontrol.infrastructure.assets.repositories;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.assets.repositories.AssetRepository;
import br.com.investcontrol.domain.assets.valueobjects.AssetType;
import br.com.investcontrol.domain.assets.valueobjects.CompanyName;
import br.com.investcontrol.domain.assets.valueobjects.Ticker;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;
import java.util.UUID;

public class JdbcAssetRepository implements AssetRepository {

    private final ConnectionFactory factory;

    public JdbcAssetRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID add(Asset asset) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_asset_create(?, ?, ?, ?::uuid)")) {
            ps.setString(1, asset.ticker().value());
            ps.setString(2, asset.companyName().value());
            ps.setString(3, asset.type().value());
            ps.setNull(4, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void update(Asset asset) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_asset_update(?, ?, ?, ?)")) {
            ps.setObject(1, asset.id());
            ps.setString(2, asset.ticker().value());
            ps.setString(3, asset.companyName().value());
            ps.setString(4, asset.type().value());
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void delete(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_asset_delete(?)")) {
            ps.setObject(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Asset> findById(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_asset_get_by_id(?)")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Asset> findByTicker(Ticker ticker) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_asset_get_by_ticker(?)")) {
            ps.setString(1, ticker.value());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    /** Shared with the watchlist repository, which lists assets. */
    public static Asset map(ResultSet rs) throws SQLException {
        return Asset.restore(
                rs.getObject("asset_id", UUID.class),
                Ticker.of(rs.getString("ticker")),
                CompanyName.of(rs.getString("company_name")),
                AssetType.of(rs.getString("type")));
    }
}
