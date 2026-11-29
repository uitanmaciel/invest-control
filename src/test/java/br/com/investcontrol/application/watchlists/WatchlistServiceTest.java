package br.com.investcontrol.application.watchlists;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.watchlists.Watchlist;
import br.com.investcontrol.domain.watchlists.WatchlistSummary;
import br.com.investcontrol.domain.watchlists.repositories.WatchlistRepository;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WatchlistServiceTest {

    private final UUID listedAsset = UUID.randomUUID();
    private UUID removedAsset;
    private int deletions;

    private final WatchlistRepository watchlists = new WatchlistRepository() {
        public UUID add(Watchlist w) { return UUID.randomUUID(); }
        public void update(Watchlist w) { }
        public void delete(UUID id) { deletions++; }
        public Optional<Watchlist> findById(UUID id) { return Optional.empty(); }
        public List<WatchlistSummary> listByAccount(UUID accountId, Pagination p) { return List.of(); }
        public void addAsset(UUID watchlistId, UUID assetId) { }
        public void removeAsset(UUID watchlistId, UUID assetId) { removedAsset = assetId; }
        public boolean containsAsset(UUID watchlistId, UUID assetId) { return assetId.equals(listedAsset); }
        public List<Asset> listAssets(UUID watchlistId, Pagination p) { return List.of(); }
    };

    private final WatchlistService service = new WatchlistService(watchlists);

    @Test
    void removesListedAsset() {
        service.removeAsset(UUID.randomUUID(), listedAsset);

        assertEquals(listedAsset, removedAsset);
    }

    @Test
    void doesNotRemoveAssetOutsideTheList() {
        assertThrows(BusinessException.class,
                () -> service.removeAsset(UUID.randomUUID(), UUID.randomUUID()));
    }

    @Test
    void doesNotDeleteMissingWatchlist() {
        assertThrows(BusinessException.class, () -> service.delete(UUID.randomUUID()));
        assertEquals(0, deletions);
    }
}
