package br.com.investcontrol.presentation;

import br.com.investcontrol.application.clients.ClientService;
import br.com.investcontrol.application.accounts.AccountService;
import br.com.investcontrol.presentation.clients.ClientMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputClosedException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.operations.OperationMenu;
import br.com.investcontrol.presentation.transactions.TransactionMenu;
import br.com.investcontrol.presentation.positions.PositionMenu;
import br.com.investcontrol.presentation.realizedresults.RealizedResultMenu;
import br.com.investcontrol.presentation.watchlists.WatchlistMenu;
import br.com.investcontrol.application.assets.AssetService;
import br.com.investcontrol.application.operations.OperationService;
import br.com.investcontrol.application.transactions.TransactionService;
import br.com.investcontrol.application.positions.PositionService;
import br.com.investcontrol.application.realizedresults.RealizedResultService;
import br.com.investcontrol.application.watchlists.WatchlistService;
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

public class Main {

    public static void main(String[] args) {
        try {
            run();
        } catch (InputClosedException e) {
            System.out.println("\nEntrada encerrada.");
        }
    }

    private static void run() {
        DatabaseErrorTranslator.configureLog();

        Configuration configuration;
        try {
            configuration = new Configuration();
            // fails early if any setting is missing
            configuration.jdbcUrl();
            configuration.user();
            configuration.password();
            configuration.cpfHmacKey();
        } catch (IllegalStateException e) {
            System.out.println("Configuração incompleta. Informe POSTGRES_DB, POSTGRES_USER, "
                    + "POSTGRES_PASSWORD e CPF_HMAC_KEY no arquivo .env ou nas variáveis de ambiente.");
            return;
        }

        var factory = new ConnectionFactory(configuration);
        var clientRepository = new JdbcClientRepository(factory);
        var accountRepository = new JdbcAccountRepository(factory);
        var console = new Console();
        var clientMenu = new ClientMenu(console,
                new ClientService(clientRepository, new HmacCpfProtector(configuration.cpfHmacKey())));
        var accountMenu = new AccountMenu(console, new AccountService(accountRepository, clientRepository), clientMenu);
        var assetMenu = new AssetMenu(console, new AssetService(new JdbcAssetRepository(factory)));
        var operationMenu = new OperationMenu(console,
                new OperationService(new JdbcOperationRepository(factory)), accountMenu, assetMenu);
        var transactionMenu = new TransactionMenu(console,
                new TransactionService(new JdbcTransactionRepository(factory)), accountMenu);
        var positionMenu = new PositionMenu(console,
                new PositionService(new JdbcPositionRepository(factory)), accountMenu);
        var realizedResultMenu = new RealizedResultMenu(console,
                new RealizedResultService(new JdbcRealizedResultRepository(factory)), accountMenu);
        var watchlistMenu = new WatchlistMenu(console,
                new WatchlistService(new JdbcWatchlistRepository(factory)), accountMenu, assetMenu);

        while (true) {
            console.show("\n=== InvestControl ===");
            console.show("1) Clientes");
            console.show("2) Contas");
            console.show("3) Ativos");
            console.show("4) Operações");
            console.show("5) Movimentações");
            console.show("6) Posições");
            console.show("7) Resultados realizados");
            console.show("8) Listas de desejo");
            console.show("0) Sair");
            switch (console.readOption("Opção")) {
                case 1 -> clientMenu.run();
                case 2 -> accountMenu.run();
                case 3 -> assetMenu.run();
                case 4 -> operationMenu.run();
                case 5 -> transactionMenu.run();
                case 6 -> positionMenu.run();
                case 7 -> realizedResultMenu.run();
                case 8 -> watchlistMenu.run();
                case 0 -> {
                    return;
                }
                default -> console.show("Opção inválida.");
            }
        }
    }
}
