package br.com.investcontrol.infrastructure.watchlists.repositories;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.watchlists.Watchlist;
import br.com.investcontrol.domain.watchlists.WatchlistSummary;
import br.com.investcontrol.domain.watchlists.repositories.WatchlistRepository;
import br.com.investcontrol.domain.watchlists.valueobjects.WatchlistName;
import br.com.investcontrol.infrastructure.assets.repositories.JdbcAssetRepository;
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

public class JdbcWatchlistRepository implements WatchlistRepository {

    private final ConnectionFactory factory;

    public JdbcWatchlistRepository(ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public UUID add(Watchlist watchlist) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_watchlist_create(?, ?::varchar, ?::uuid)")) {
            ps.setObject(1, watchlist.accountId());
            ps.setString(2, watchlist.name().value());
            ps.setNull(3, Types.NULL);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getObject(1, UUID.class);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void update(Watchlist watchlist) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_watchlist_update(?, ?::varchar)")) {
            ps.setObject(1, watchlist.id());
            ps.setString(2, watchlist.name().value());
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void delete(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_watchlist_delete(?)")) {
            ps.setObject(1, id);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public Optional<Watchlist> findById(UUID id) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_watchlist_get_by_id(?)")) {
            ps.setObject(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<WatchlistSummary> listByAccount(UUID accountId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_watchlist_list_by_account(?, ?, ?)")) {
            ps.setObject(1, accountId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<WatchlistSummary> watchlists = new ArrayList<>();
                while (rs.next()) {
                    watchlists.add(new WatchlistSummary(
                            rs.getObject("watchlist_id", UUID.class),
                            rs.getString("watchlist_name"),
                            rs.getInt("assets_count")));
                }
                return watchlists;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void addAsset(UUID watchlistId, UUID assetId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_watchlist_item_create(?, ?)")) {
            ps.setObject(1, watchlistId);
            ps.setObject(2, assetId);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public void removeAsset(UUID watchlistId, UUID assetId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("CALL sp_watchlist_item_delete(?, ?)")) {
            ps.setObject(1, watchlistId);
            ps.setObject(2, assetId);
            ps.execute();
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public boolean containsAsset(UUID watchlistId, UUID assetId) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT fn_watchlist_item_exists(?, ?)")) {
            ps.setObject(1, watchlistId);
            ps.setObject(2, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBoolean(1);
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    @Override
    public List<Asset> listAssets(UUID watchlistId, Pagination pagination) {
        try (Connection c = factory.open();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM fn_watchlist_item_list_assets(?, ?, ?)")) {
            ps.setObject(1, watchlistId);
            ps.setInt(2, pagination.page());
            ps.setInt(3, pagination.size());
            try (ResultSet rs = ps.executeQuery()) {
                List<Asset> assets = new ArrayList<>();
                while (rs.next()) {
                    assets.add(JdbcAssetRepository.map(rs));
                }
                return assets;
            }
        } catch (SQLException e) {
            throw DatabaseErrorTranslator.translate(e);
        }
    }

    private static Watchlist map(ResultSet rs) throws SQLException {
        return Watchlist.restore(
                rs.getObject("watchlist_id", UUID.class),
                rs.getObject("account_id", UUID.class),
                WatchlistName.of(rs.getString("watchlist_name")));
    }
}
