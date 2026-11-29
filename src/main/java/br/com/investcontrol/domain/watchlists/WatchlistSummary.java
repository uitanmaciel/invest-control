package br.com.investcontrol.domain.watchlists;

import java.util.UUID;

/** Read-only view of a watchlist in a listing, with how many assets it has. */
public record WatchlistSummary(UUID id, String name, int assetsCount) {
}
