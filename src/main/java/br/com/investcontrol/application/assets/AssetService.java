package br.com.investcontrol.application.assets;

import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.assets.repositories.AssetRepository;
import br.com.investcontrol.domain.assets.valueobjects.AssetType;
import br.com.investcontrol.domain.assets.valueobjects.CompanyName;
import br.com.investcontrol.domain.assets.valueobjects.Ticker;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import java.util.Optional;
import java.util.UUID;

/** Asset use cases: only orchestrates. Rules and validations live in the domain. */
public class AssetService {

    private final AssetRepository repository;

    public AssetService(AssetRepository repository) {
        this.repository = repository;
    }

    public UUID register(String ticker, String companyName, String type) {
        return repository.add(Asset.create(Ticker.of(ticker), CompanyName.of(companyName), AssetType.of(type)));
    }

    public void update(UUID id, String ticker, String companyName, String type) {
        Asset asset = find(id);
        asset.changeDetails(Ticker.of(ticker), CompanyName.of(companyName), AssetType.of(type));
        repository.update(asset);
    }

    public void delete(UUID id) {
        find(id);
        repository.delete(id);
    }

    public Optional<Asset> findById(UUID id) {
        return repository.findById(id);
    }

    public Optional<Asset> findByTicker(String ticker) {
        return repository.findByTicker(Ticker.of(ticker));
    }

    private Asset find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new BusinessException("Ativo não encontrado."));
    }
}
