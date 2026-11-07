package br.com.investcontrol.domain.assets.repositories;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.assets.valueobjects.Ticker;

import java.util.Optional;
import java.util.UUID;

public interface AssetRepository {

    /** Persists a new asset and returns the generated id. */
    UUID add(Asset asset);
    void update(Asset asset);
    void delete(UUID id);
    Optional<Asset> findById(UUID id);
    Optional<Asset> findByTicker(Ticker ticker);
}
