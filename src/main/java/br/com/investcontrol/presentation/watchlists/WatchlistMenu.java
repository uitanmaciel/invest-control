package br.com.investcontrol.presentation.watchlists;

import br.com.investcontrol.application.watchlists.WatchlistService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.watchlists.WatchlistSummary;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.util.List;
import java.util.Optional;

public class WatchlistMenu {

    private static final String TITLE = "Listas de desejo";
    private static final String HINT = "Listas de ativos que você quer acompanhar, como Favoritos ou Dividendos.";
    private static final List<String> LIST_HEADERS = List.of("Nome da lista", "Ativos");
    private static final List<String> ASSET_HEADERS = List.of("Código", "Empresa", "Tipo");
    private static final List<String> OPTIONS = List.of(
            "Criar uma nova lista",
            "Ver as listas de uma conta",
            "Adicionar um ativo a uma lista",
            "Remover um ativo de uma lista",
            "Ver os ativos de uma lista",
            "Renomear uma lista",
            "Excluir uma lista",
            "Voltar");

    private final Console console;
    private final WatchlistService service;
    private final AccountMenu accountMenu;
    private final AssetMenu assetMenu;

    public WatchlistMenu(Console console, WatchlistService service, AccountMenu accountMenu, AssetMenu assetMenu) {
        this.console = console;
        this.service = service;
        this.accountMenu = accountMenu;
        this.assetMenu = assetMenu;
    }

    public void run() {
        while (true) {
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> create();
                    case 1 -> accountMenu.selectAccount().ifPresent(this::list);
                    case 2 -> addAsset();
                    case 3 -> removeAsset();
                    case 4 -> showAssets();
                    case 5 -> rename();
                    case 6 -> delete();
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

    private void create() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        service.create(account.get().id(), console.read("Nome da lista, até 20 letras (ex.: Favoritos)"));
        console.show("Lista criada.");
    }

    private void list(Account account) {
        console.showPaged("Listas da conta " + account.number(), "Esta conta ainda não tem listas.", LIST_HEADERS,
                page -> service.listByAccount(account.id(), page), this::listCells);
    }

    private void addAsset() {
        selectWatchlist().ifPresent(watchlist -> assetMenu.select().ifPresent(asset -> {
            service.addAsset(watchlist.id(), asset.id());
            console.show("Ativo adicionado à lista " + watchlist.name() + ".");
        }));
    }

    private void removeAsset() {
        selectWatchlist().ifPresent(watchlist -> assetMenu.select().ifPresent(asset -> {
            service.removeAsset(watchlist.id(), asset.id());
            console.show("Ativo removido da lista " + watchlist.name() + ".");
        }));
    }

    private void showAssets() {
        selectWatchlist().ifPresent(watchlist -> console.showPaged("Ativos da lista " + watchlist.name(),
                "Esta lista ainda não tem ativos.", ASSET_HEADERS,
                page -> service.listAssets(watchlist.id(), page), this::assetCells));
    }

    private void rename() {
        selectWatchlist().ifPresent(watchlist -> {
            service.rename(watchlist.id(), console.read("Novo nome da lista (atual: " + watchlist.name() + ")"));
            console.show("Lista renomeada.");
        });
    }

    private void delete() {
        selectWatchlist().ifPresent(watchlist -> {
            if (console.confirm("Excluir a lista " + watchlist.name() + " e todos os seus ativos?")) {
                service.delete(watchlist.id());
                console.show("Lista excluída.");
            }
        });
    }

    private Optional<WatchlistSummary> selectWatchlist() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return Optional.empty();
        }
        return console.choosePaged("Escolha a lista", "Esta conta ainda não tem listas.", LIST_HEADERS,
                page -> service.listByAccount(account.get().id(), page), this::listCells);
    }

    private List<String> listCells(WatchlistSummary w) {
        return List.of(w.name(), String.valueOf(w.assetsCount()));
    }

    private List<String> assetCells(Asset a) {
        return List.of(a.ticker().value(), a.companyName().value(), a.type().value());
    }
}
