package br.com.investcontrol.presentation.assets;

import br.com.investcontrol.application.assets.AssetService;
import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AssetMenu {

    private static final String TITLE = "Ativos";
    private static final String HINT = "Papéis que podem ser negociados, como ações, fundos e ETFs.";
    private static final List<String> OPTIONS = List.of(
            "Cadastrar novo ativo",
            "Buscar ativo pelo código (ticker)",
            "Alterar dados de um ativo",
            "Excluir um ativo",
            "Voltar");

    private final Console console;
    private final AssetService service;

    public AssetMenu(Console console, AssetService service) {
        this.console = console;
        this.service = service;
    }

    public void run() {
        while (true) {
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> register();
                    case 1 -> select().ifPresent(a -> console.show("Ativo: " + describe(a)));
                    case 2 -> update();
                    case 3 -> delete();
                    default -> {
                    }
                }
            } catch (BusinessException e) {
                console.show(e.getMessage());
            } catch (InputCancelledException e) {
                // back to the menu
            }
        }
    }

    /** Looks up an asset by ticker; also used by the other menus. */
    public Optional<Asset> select() {
        Optional<Asset> asset = service.findByTicker(console.read("Código do ativo, ex.: PETR4"));
        if (asset.isEmpty()) {
            console.show("Nenhum ativo com esse código. Confira o ticker e tente de novo.");
        }
        return asset;
    }

    /** Ticker of an asset for display, used where only the id is known. */
    public String label(UUID assetId) {
        return service.findById(assetId).map(a -> a.ticker().value()).orElse("(ativo não encontrado)");
    }

    private void register() {
        String ticker = console.read("Código do ativo (ticker), ex.: PETR4");
        String companyName = console.read("Nome da empresa ou do fundo, ex.: Petrobras");
        String type = console.read("Tipo: ACAO (ação), FII (fundo imobiliário) ou ETF");
        service.register(ticker, companyName, type);
        console.show("Ativo cadastrado.");
    }

    private void update() {
        Optional<Asset> chosen = select();
        if (chosen.isEmpty()) {
            return;
        }
        Asset current = chosen.get();
        String ticker = console.read("Novo código (Enter mantém \"" + current.ticker() + "\")");
        String companyName = console.read("Novo nome (Enter mantém \"" + current.companyName() + "\")");
        String type = console.read("Novo tipo (Enter mantém \"" + current.type() + "\")");
        service.update(current.id(),
                ticker.isEmpty() ? current.ticker().value() : ticker,
                companyName.isEmpty() ? current.companyName().value() : companyName,
                type.isEmpty() ? current.type().value() : type);
        console.show("Dados do ativo atualizados.");
    }

    private void delete() {
        select().ifPresent(asset -> {
            if (console.confirm("Excluir o ativo " + asset.ticker() + "?")) {
                service.delete(asset.id());
                console.show("Ativo excluído.");
            }
        });
    }

    private String describe(Asset a) {
        return a.ticker() + " | " + a.companyName() + " | " + a.type();
    }
}
