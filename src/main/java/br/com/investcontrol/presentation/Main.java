package br.com.investcontrol.presentation;

import br.com.investcontrol.application.clients.ClientService;
import br.com.investcontrol.application.accounts.AccountService;
import br.com.investcontrol.presentation.clients.ClientMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.infrastructure.clients.repositories.JdbcClientRepository;
import br.com.investcontrol.infrastructure.clients.services.HmacCpfProtector;
import br.com.investcontrol.infrastructure.shared.database.ConnectionFactory;
import br.com.investcontrol.infrastructure.shared.database.DatabaseErrorTranslator;
import br.com.investcontrol.infrastructure.shared.configuration.Configuration;
import br.com.investcontrol.infrastructure.accounts.repositories.JdbcAccountRepository;

public class Main {

    public static void main(String[] args) {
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

        while (true) {
            console.show("\n=== InvestControl ===");
            console.show("1) Clientes");
            console.show("2) Contas");
            console.show("0) Sair");
            switch (console.readOption("Opção")) {
                case 1 -> clientMenu.run();
                case 2 -> accountMenu.run();
                case 0 -> {
                    return;
                }
                default -> console.show("Opção inválida.");
            }
        }
    }
}
