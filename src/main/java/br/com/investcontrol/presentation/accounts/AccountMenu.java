package br.com.investcontrol.presentation.accounts;

import br.com.investcontrol.application.accounts.AccountService;
import br.com.investcontrol.presentation.clients.ClientMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;

import java.util.List;
import java.util.Optional;

public class AccountMenu {

    private final Console console;
    private final AccountService service;
    private final ClientMenu clientMenu;

    public AccountMenu(Console console, AccountService service, ClientMenu clientMenu) {
        this.console = console;
        this.service = service;
        this.clientMenu = clientMenu;
    }

    public void run() {
        while (true) {
            console.show("\n=== Contas ===");
            console.show("1) Abrir conta");
            console.show("2) Listar contas de um cliente");
            console.show("3) Atualizar conta");
            console.show("4) Excluir conta");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> open();
                    case 2 -> clientMenu.select().ifPresent(this::list);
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

    private void open() {
        Optional<Client> client = clientMenu.select();
        if (client.isEmpty()) {
            return;
        }
        service.open(client.get().id(), console.read("Número da conta"));
        console.show("Conta aberta.");
    }

    private void list(Client client) {
        List<Account> accounts = service.listByClient(client.id(), 1);
        if (accounts.isEmpty()) {
            console.show("O cliente não possui contas.");
        }
        accounts.forEach(c -> console.show(describe(c)));
    }

    private Optional<Account> selectAccount() {
        Optional<Client> client = clientMenu.select();
        if (client.isEmpty()) {
            return Optional.empty();
        }
        List<Account> accounts = service.listByClient(client.get().id(), 1);
        if (accounts.isEmpty()) {
            console.show("O cliente não possui contas.");
            return Optional.empty();
        }
        return console.choose(accounts, this::describe);
    }

    private void update() {
        Optional<Account> chosen = selectAccount();
        if (chosen.isEmpty()) {
            return;
        }
        Account current = chosen.get();
        String number = console.read("Número [" + current.number() + "]");
        console.show("Status: 1) Ativa  2) Inativa  3) Encerrada");
        AccountStatus status = switch (console.readOption("Status [" + label(current.status()) + "]")) {
            case 1 -> AccountStatus.ACTIVE;
            case 2 -> AccountStatus.INACTIVE;
            case 3 -> AccountStatus.CLOSED;
            default -> current.status();
        };
        service.update(current.id(), number.isEmpty() ? current.number().value() : number, status);
        console.show("Conta atualizada.");
    }

    private void delete() {
        selectAccount().ifPresent(account -> {
            if (console.confirm("Excluir a conta " + account.number() + "?")) {
                service.delete(account.id());
                console.show("Conta excluída.");
            }
        });
    }

    private String describe(Account c) {
        return "Conta " + c.number() + " | " + label(c.status());
    }

    private static String label(AccountStatus status) {
        return switch (status) {
            case ACTIVE -> "Ativa";
            case INACTIVE -> "Inativa";
            case CLOSED -> "Encerrada";
        };
    }
}
