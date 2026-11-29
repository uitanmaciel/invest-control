package br.com.investcontrol.application.watchlists;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.shared.valueobjects.Pagination;
import br.com.investcontrol.domain.watchlists.Watchlist;
import br.com.investcontrol.domain.watchlists.WatchlistSummary;
import br.com.investcontrol.domain.watchlists.repositories.WatchlistRepository;
import br.com.investcontrol.domain.watchlists.valueobjects.WatchlistName;

import java.util.List;
import java.util.UUID;

/** Watchlist use cases: only orchestrates. Rules and validations live in the domain. */
public class WatchlistService {

    public static final int PAGE_SIZE = 10;

    private final WatchlistRepository repository;

    public WatchlistService(WatchlistRepository repository) {
        this.repository = repository;
    }

    public UUID create(UUID accountId, String name) {
        return repository.add(Watchlist.create(accountId, WatchlistName.of(name)));
    }

    public void rename(UUID id, String name) {
        Watchlist watchlist = find(id);
        watchlist.rename(WatchlistName.of(name));
        repository.update(watchlist);
    }

    public void delete(UUID id) {
        find(id);
        repository.delete(id);
    }

    public List<WatchlistSummary> listByAccount(UUID accountId, int page) {
        return repository.listByAccount(accountId, Pagination.of(page, PAGE_SIZE));
    }

    public void addAsset(UUID watchlistId, UUID assetId) {
        repository.addAsset(watchlistId, assetId);
    }

    public void removeAsset(UUID watchlistId, UUID assetId) {
        if (!repository.containsAsset(watchlistId, assetId)) {
            throw new BusinessException("Este ativo não está nesta lista.");
        }
        repository.removeAsset(watchlistId, assetId);
    }

    public List<Asset> listAssets(UUID watchlistId, int page) {
        return repository.listAssets(watchlistId, Pagination.of(page, PAGE_SIZE));
    }

    private Watchlist find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Lista não encontrada."));
    }
}
