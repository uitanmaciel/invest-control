package br.com.investcontrol.domain.watchlists;

import br.com.investcontrol.domain.watchlists.valueobjects.WatchlistName;

import java.util.Objects;
import java.util.UUID;

/** Named list of assets an account wants to follow. Its assets are kept by the repository. */
public class Watchlist {

    private final UUID id;
    private final UUID accountId;
    private WatchlistName name;

    private Watchlist(UUID id, UUID accountId, WatchlistName name) {
        this.id = id;
        this.accountId = Objects.requireNonNull(accountId);
        this.name = Objects.requireNonNull(name);
    }

    public static Watchlist create(UUID accountId, WatchlistName name) {
        return new Watchlist(null, accountId, name);
    }

    public static Watchlist restore(UUID id, UUID accountId, WatchlistName name) {
        return new Watchlist(Objects.requireNonNull(id), accountId, name);
    }

    public void rename(WatchlistName name) {
        this.name = Objects.requireNonNull(name);
    }

    public UUID id() {
        return id;
    }

    public UUID accountId() {
        return accountId;
    }

    public WatchlistName name() {
        return name;
    }
}
