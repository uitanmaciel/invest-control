package br.com.investcontrol.presentation.assets;

import br.com.investcontrol.application.assets.AssetService;
import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.shared.Console;

import java.util.Optional;
import java.util.UUID;

public class AssetMenu {

    private final Console console;
    private final AssetService service;

    public AssetMenu(Console console, AssetService service) {
        this.console = console;
        this.service = service;
    }

    public void run() {
        while (true) {
            console.show("\n=== Ativos ===");
            console.show("1) Cadastrar");
            console.show("2) Buscar por ticker");
            console.show("3) Atualizar");
            console.show("4) Excluir");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> register();
                    case 2 -> select().ifPresent(a -> console.show(describe(a)));
                    case 3 -> update();
                    case 4 -> delete();
                    case 0 -> {
                        return;
                    }
                    default -> console.show("Opção inválida.");
                }
            } catch (BusinessException e) {
                console.show(e.getMessage());
            }
        }
    }

    /** Looks up an asset by ticker; also used by the other menus. */
    public Optional<Asset> select() {
        Optional<Asset> asset = service.findByTicker(console.read("Ticker"));
        if (asset.isEmpty()) {
            console.show("Ativo não encontrado.");
        }
        return asset;
    }

    /** Ticker of an asset for display, used where only the id is known. */
    public String label(UUID assetId) {
        return service.findById(assetId).map(a -> a.ticker().value()).orElse("(ativo removido)");
    }

    private void register() {
        String ticker = console.read("Ticker");
        String companyName = console.read("Nome da empresa");
        String type = console.read("Tipo (ex.: ACAO, FII, ETF)");
        service.register(ticker, companyName, type);
        console.show("Ativo cadastrado.");
    }

    private void update() {
        Optional<Asset> chosen = select();
        if (chosen.isEmpty()) {
            return;
        }
        Asset current = chosen.get();
        String ticker = console.read("Ticker [" + current.ticker() + "]");
        String companyName = console.read("Nome da empresa [" + current.companyName() + "]");
        String type = console.read("Tipo [" + current.type() + "]");
        service.update(current.id(),
                ticker.isEmpty() ? current.ticker().value() : ticker,
                companyName.isEmpty() ? current.companyName().value() : companyName,
                type.isEmpty() ? current.type().value() : type);
        console.show("Ativo atualizado.");
    }

    private void delete() {
        select().ifPresent(asset -> {
            if (console.confirm("Excluir " + asset.ticker() + "?")) {
                service.delete(asset.id());
                console.show("Ativo excluído.");
            }
        });
    }

    private String describe(Asset a) {
        return a.ticker() + " | " + a.companyName() + " | " + a.type();
    }
}
