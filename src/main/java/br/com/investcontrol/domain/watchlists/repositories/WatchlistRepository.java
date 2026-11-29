package br.com.investcontrol.domain.watchlists.repositories;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.watchlists.Watchlist;
import br.com.investcontrol.domain.watchlists.WatchlistSummary;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WatchlistRepository {

    /** Persists a new watchlist and returns the generated id. */
    UUID add(Watchlist watchlist);
    void update(Watchlist watchlist);
    void delete(UUID id);
    Optional<Watchlist> findById(UUID id);
    List<WatchlistSummary> listByAccount(UUID accountId, Pagination pagination);
    void addAsset(UUID watchlistId, UUID assetId);
    void removeAsset(UUID watchlistId, UUID assetId);
    boolean containsAsset(UUID watchlistId, UUID assetId);
    List<Asset> listAssets(UUID watchlistId, Pagination pagination);
}
