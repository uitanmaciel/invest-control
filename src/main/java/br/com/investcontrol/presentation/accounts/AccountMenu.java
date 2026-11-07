package br.com.investcontrol.presentation.accounts;

import br.com.investcontrol.application.accounts.AccountService;
import br.com.investcontrol.presentation.clients.ClientMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;
import br.com.investcontrol.domain.clients.Client;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.accounts.enums.AccountStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class AccountMenu {

    private static final String TITLE = "Contas";
    private static final String HINT = "Contas de investimento. Um cliente pode ter mais de uma conta.";
    private static final List<String> HEADERS = List.of("Número da conta", "Situação");
    private static final List<String> OPTIONS = List.of(
            "Abrir nova conta para um cliente",
            "Ver as contas de um cliente",
            "Mudar a situação de uma conta",
            "Excluir uma conta",
            "Voltar");
    private static final List<AccountStatus> STATUSES = List.of(
            AccountStatus.ACTIVE, AccountStatus.INACTIVE, AccountStatus.CLOSED);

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
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> open();
                    case 1 -> clientMenu.select().ifPresent(this::list);
                    case 2 -> changeStatus();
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

    /** Picks a client, then one of their accounts; also used by the other menus. */
    public Optional<Account> selectAccount() {
        Optional<Client> client = clientMenu.select();
        if (client.isEmpty()) {
            return Optional.empty();
        }
        return console.choosePaged("Escolha a conta", "Este cliente ainda não tem contas.", HEADERS,
                page -> service.listByClient(client.get().id(), page), this::cells);
    }

    private void open() {
        Optional<Client> client = clientMenu.select();
        if (client.isEmpty()) {
            return;
        }
        UUID id = service.open(client.get().id());
        service.findById(id).ifPresent(a -> console.show(
                "Conta " + a.number() + " aberta com sucesso. O número é gerado automaticamente."));
    }

    private void list(Client client) {
        console.showPaged("Contas de " + client.name(), "Este cliente ainda não tem contas.", HEADERS,
                page -> service.listByClient(client.id(), page), this::cells);
    }

    private void changeStatus() {
        Optional<Account> chosen = selectAccount();
        if (chosen.isEmpty()) {
            return;
        }
        Account current = chosen.get();
        int index = console.menu("Situação da conta " + current.number(),
                "Escolha a nova situação. Atual: " + label(current.status()) + ".",
                List.of("Ativa", "Inativa", "Encerrada"));
        if (index < 0) {
            return;
        }
        service.changeStatus(current.id(), STATUSES.get(index));
        console.show("Situação da conta atualizada.");
    }

    private void delete() {
        selectAccount().ifPresent(account -> {
            if (console.confirm("Excluir a conta " + account.number() + "?")) {
                service.delete(account.id());
                console.show("Conta excluída.");
            }
        });
    }

    private List<String> cells(Account a) {
        return List.of(a.number().value(), label(a.status()));
    }

    private static String label(AccountStatus status) {
        return switch (status) {
            case ACTIVE -> "Ativa";
            case INACTIVE -> "Inativa";
            case CLOSED -> "Encerrada";
        };
    }
}
