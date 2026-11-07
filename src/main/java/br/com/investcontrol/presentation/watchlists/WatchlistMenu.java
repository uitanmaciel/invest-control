package br.com.investcontrol.presentation.watchlists;

import br.com.investcontrol.application.watchlists.WatchlistService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.watchlists.Watchlist;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.shared.Console;

import java.util.Optional;

public class WatchlistMenu {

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
            console.show("\n=== Listas de desejo ===");
            console.show("1) Criar lista");
            console.show("2) Listar listas de uma conta");
            console.show("3) Adicionar ativo a uma lista");
            console.show("4) Remover ativo de uma lista");
            console.show("5) Ver ativos de uma lista");
            console.show("6) Renomear lista");
            console.show("7) Excluir lista");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> create();
                    case 2 -> accountMenu.selectAccount().ifPresent(this::list);
                    case 3 -> addAsset();
                    case 4 -> removeAsset();
                    case 5 -> showAssets();
                    case 6 -> rename();
                    case 7 -> delete();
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

    private void create() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        service.create(account.get().id(), console.read("Nome da lista"));
        console.show("Lista criada.");
    }

    private void list(Account account) {
        console.showPaged("A conta não possui listas.",
                page -> service.listByAccount(account.id(), page), WatchlistService.PAGE_SIZE,
                w -> w.name().value());
    }

    private void addAsset() {
        selectWatchlist().ifPresent(watchlist -> assetMenu.select().ifPresent(asset -> {
            service.addAsset(watchlist.id(), asset.id());
            console.show("Ativo adicionado à lista.");
        }));
    }

    private void removeAsset() {
        selectWatchlist().ifPresent(watchlist -> assetMenu.select().ifPresent(asset -> {
            service.removeAsset(watchlist.id(), asset.id());
            console.show("Ativo removido da lista.");
        }));
    }

    private void showAssets() {
        selectWatchlist().ifPresent(watchlist -> {
            console.showPaged("A lista não possui ativos.",
                    page -> service.listAssets(watchlist.id(), page), WatchlistService.PAGE_SIZE,
                    a -> a.ticker() + " | " + a.companyName());
        });
    }

    private void rename() {
        selectWatchlist().ifPresent(watchlist -> {
            service.rename(watchlist.id(), console.read("Novo nome [" + watchlist.name() + "]"));
            console.show("Lista renomeada.");
        });
    }

    private void delete() {
        selectWatchlist().ifPresent(watchlist -> {
            if (console.confirm("Excluir a lista " + watchlist.name() + "?")) {
                service.delete(watchlist.id());
                console.show("Lista excluída.");
            }
        });
    }

    private Optional<Watchlist> selectWatchlist() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return Optional.empty();
        }
        return console.choosePaged("A conta não possui listas.",
                page -> service.listByAccount(account.get().id(), page), WatchlistService.PAGE_SIZE,
                w -> w.name().value());
    }
}
