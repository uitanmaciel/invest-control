package br.com.investcontrol.presentation.transactions;

import br.com.investcontrol.application.transactions.TransactionService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.transactions.Transaction;
import br.com.investcontrol.domain.transactions.enums.TransactionType;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;

import java.util.Optional;

public class TransactionMenu {

    private final Console console;
    private final TransactionService service;
    private final AccountMenu accountMenu;

    public TransactionMenu(Console console, TransactionService service, AccountMenu accountMenu) {
        this.console = console;
        this.service = service;
        this.accountMenu = accountMenu;
    }

    public void run() {
        while (true) {
            console.show("\n=== Movimentações ===");
            console.show("1) Depósito");
            console.show("2) Retirada");
            console.show("3) Atualizar movimentação manual");
            console.show("4) Excluir movimentação manual");
            console.show("5) Listar movimentações de uma conta");
            console.show("6) Saldo de uma conta");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> register(TransactionType.CREDIT);
                    case 2 -> register(TransactionType.DEBIT);
                    case 3 -> update();
                    case 4 -> delete();
                    case 5 -> accountMenu.selectAccount().ifPresent(this::list);
                    case 6 -> accountMenu.selectAccount().ifPresent(a ->
                            console.show("Saldo: " + service.balance(a.id())));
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

    private void register(TransactionType type) {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        String amount = console.read("Valor");
        service.register(account.get().id(), type, amount);
        console.show("Movimentação registrada.");
    }

    private void update() {
        Optional<Transaction> chosen = selectTransaction();
        if (chosen.isEmpty()) {
            return;
        }
        console.show("Tipo: 1) Depósito  2) Retirada");
        TransactionType type = switch (console.readOption("Tipo")) {
            case 1 -> TransactionType.CREDIT;
            case 2 -> TransactionType.DEBIT;
            default -> throw new BusinessException("Tipo de movimentação inválido.");
        };
        String amount = console.read("Valor");
        service.update(chosen.get().id(), type, amount);
        console.show("Movimentação atualizada.");
    }

    private void delete() {
        selectTransaction().ifPresent(transaction -> {
            if (console.confirm("Excluir a movimentação " + describe(transaction) + "?")) {
                service.delete(transaction.id());
                console.show("Movimentação excluída.");
            }
        });
    }

    private Optional<Transaction> selectTransaction() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return Optional.empty();
        }
        return console.choosePaged("A conta não possui movimentações.",
                page -> service.listByAccount(account.get().id(), page), TransactionService.PAGE_SIZE,
                this::describe);
    }

    private void list(Account account) {
        console.showPaged("A conta não possui movimentações.",
                page -> service.listByAccount(account.id(), page), TransactionService.PAGE_SIZE, this::describe);
    }

    private String describe(Transaction t) {
        String origin = t.operationId().isPresent() ? " | vinculada a operação" : "";
        return t.date().toLocalDate() + " | " + label(t.type()) + " | " + t.value() + origin;
    }

    private static String label(TransactionType type) {
        return type == TransactionType.CREDIT ? "Crédito" : "Débito";
    }
}
