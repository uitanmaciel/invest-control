package br.com.investcontrol.presentation;

import br.com.investcontrol.application.clients.ClientService;
import br.com.investcontrol.application.accounts.AccountService;
import br.com.investcontrol.application.assets.AssetService;
import br.com.investcontrol.application.operations.OperationService;
import br.com.investcontrol.application.transactions.TransactionService;
import br.com.investcontrol.application.positions.PositionService;
import br.com.investcontrol.application.realizedresults.RealizedResultService;
import br.com.investcontrol.application.watchlists.WatchlistService;
import br.com.investcontrol.presentation.clients.ClientMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.operations.OperationMenu;
import br.com.investcontrol.presentation.transactions.TransactionMenu;
import br.com.investcontrol.presentation.positions.PositionMenu;
import br.com.investcontrol.presentation.realizedresults.RealizedResultMenu;
import br.com.investcontrol.presentation.watchlists.WatchlistMenu;
import br.com.investcontrol.infrastructure.clients.repositories.JdbcClientRepository;
import br.com.investcontrol.infrastructure.clients.services.HmacCpfProtector;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;
import br.com.investcontrol.infrastructure.shared.configuration.Configuration;
import br.com.investcontrol.infrastructure.accounts.repositories.JdbcAccountRepository;
import br.com.investcontrol.infrastructure.assets.repositories.JdbcAssetRepository;
import br.com.investcontrol.infrastructure.operations.repositories.JdbcOperationRepository;
import br.com.investcontrol.infrastructure.transactions.repositories.JdbcTransactionRepository;
import br.com.investcontrol.infrastructure.positions.repositories.JdbcPositionRepository;
import br.com.investcontrol.infrastructure.realizedresults.repositories.JdbcRealizedResultRepository;
import br.com.investcontrol.infrastructure.watchlists.repositories.JdbcWatchlistRepository;

import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

import java.io.IOException;
import java.util.List;

public class Main {

    private static final List<String> OPTIONS = List.of(
            "Clientes", "Contas", "Ativos", "Compras e vendas", "Movimentações de dinheiro",
            "Posições (o que você tem)", "Resultados (lucros e prejuízos)", "Listas de desejo", "Sair do sistema");

    public static void main(String[] args) throws IOException {
        Screen screen = new TerminalScreen(new DefaultTerminalFactory().createTerminal());
        screen.startScreen();
        try {
            run(screen);
        } finally {
            screen.stopScreen();
        }
    }

    /** Wires the layers and runs the main menu until the user leaves. Takes the screen so tests can pass a virtual one. */
    public static void run(Screen screen) {
        DatabaseErrorTranslator.configureLog();
        var console = new Console(screen);

        Configuration configuration;
        try {
            configuration = new Configuration();
            // fails early if any setting is missing
            configuration.jdbcUrl();
            configuration.user();
            configuration.password();
            configuration.cpfHmacKey();
        } catch (IllegalStateException e) {
            console.show("Configuração incompleta. Informe POSTGRES_DB, POSTGRES_USER, "
                    + "POSTGRES_PASSWORD e CPF_HMAC_KEY no arquivo .env ou nas variáveis de ambiente.");
            console.menu("Configuração", "Não foi possível iniciar o sistema.", List.of("Sair"));
            return;
        }

        var factory = new ConnectionFactory(configuration);
        var clientRepository = new JdbcClientRepository(factory);
        var accountRepository = new JdbcAccountRepository(factory);
        var assetMenu = new AssetMenu(console, new AssetService(new JdbcAssetRepository(factory)));
        var clientMenu = new ClientMenu(console,
                new ClientService(clientRepository, new HmacCpfProtector(configuration.cpfHmacKey())));
        var accountMenu = new AccountMenu(console,
                new AccountService(accountRepository), clientMenu);
        var operationMenu = new OperationMenu(console,
                new OperationService(new JdbcOperationRepository(factory), accountRepository),
                accountMenu, assetMenu);
        var transactionMenu = new TransactionMenu(console,
                new TransactionService(new JdbcTransactionRepository(factory), accountRepository), accountMenu);
        var positionMenu = new PositionMenu(console,
                new PositionService(new JdbcPositionRepository(factory)), accountMenu);
        var realizedResultMenu = new RealizedResultMenu(console,
                new RealizedResultService(new JdbcRealizedResultRepository(factory)), accountMenu);
        var watchlistMenu = new WatchlistMenu(console,
                new WatchlistService(new JdbcWatchlistRepository(factory)), accountMenu, assetMenu);

        while (true) {
            switch (console.menu("Menu principal", "Escolha uma área do sistema:", OPTIONS)) {
                case 0 -> clientMenu.run();
                case 1 -> accountMenu.run();
                case 2 -> assetMenu.run();
                case 3 -> operationMenu.run();
                case 4 -> transactionMenu.run();
                case 5 -> positionMenu.run();
                case 6 -> realizedResultMenu.run();
                case 7 -> watchlistMenu.run();
                default -> {
                    return;
                }
            }
        }
    }
}
