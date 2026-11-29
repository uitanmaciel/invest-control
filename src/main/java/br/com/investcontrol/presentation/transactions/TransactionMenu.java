package br.com.investcontrol.presentation.transactions;

import br.com.investcontrol.application.transactions.TransactionService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.domain.transactions.Transaction;
import br.com.investcontrol.domain.transactions.enums.TransactionType;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class TransactionMenu {

    private static final String TITLE = "Movimentações de dinheiro";
    private static final String HINT = "Entradas e saídas de dinheiro da conta. Compras e vendas de ativos ficam em Compras e vendas.";
    private static final List<String> HEADERS = List.of("Data", "Tipo", "Valor (R$)", "Origem");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final List<String> OPTIONS = List.of(
            "Depósito (dinheiro que entra na conta)",
            "Retirada (dinheiro que sai da conta)",
            "Corrigir uma movimentação manual",
            "Excluir uma movimentação manual",
            "Ver as movimentações de uma conta",
            "Ver o saldo de uma conta",
            "Ver as contas com saldo negativo",
            "Voltar");
    private static final List<String> NEGATIVE_HEADERS = List.of("Número da conta", "Cliente", "Saldo (R$)");
    private static final List<TransactionType> TYPES = List.of(TransactionType.CREDIT, TransactionType.DEBIT);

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
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> register(TransactionType.CREDIT);
                    case 1 -> register(TransactionType.DEBIT);
                    case 2 -> update();
                    case 3 -> delete();
                    case 4 -> accountMenu.selectAccount().ifPresent(this::list);
                    case 5 -> accountMenu.selectAccount().ifPresent(a ->
                            console.show("Saldo da conta " + a.number() + ": R$ " + service.balance(a.id())));
                    case 6 -> listNegativeBalances();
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

    private void register(TransactionType type) {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        String amount = console.read("Valor em reais (ex.: 1500,00)");
        service.register(account.get().id(), type, amount);
        console.show(type == TransactionType.CREDIT ? "Depósito registrado." : "Retirada registrada.");
    }

    private void update() {
        Optional<Transaction> chosen = selectTransaction();
        if (chosen.isEmpty()) {
            return;
        }
        int index = console.menu("Novo tipo da movimentação",
                "Só movimentações feitas à mão podem ser corrigidas.",
                List.of("Depósito", "Retirada"));
        if (index < 0) {
            return;
        }
        String amount = console.read("Novo valor em reais (ex.: 1500,00)");
        service.update(chosen.get().id(), TYPES.get(index), amount);
        console.show("Movimentação corrigida.");
    }

    private void delete() {
        selectTransaction().ifPresent(transaction -> {
            if (console.confirm("Excluir esta movimentação de R$ " + transaction.value() + "?")) {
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
        return console.choosePaged("Escolha a movimentação",
                "Esta conta ainda não tem movimentações.", HEADERS,
                page -> service.listByAccount(account.get().id(), page), this::cells);
    }

    private void list(Account account) {
        console.showPaged("Movimentações da conta " + account.number(),
                "Esta conta ainda não tem movimentações.", HEADERS,
                page -> service.listByAccount(account.id(), page), this::cells);
    }

    private void listNegativeBalances() {
        console.showPaged("Contas com saldo negativo", "Nenhuma conta está com saldo negativo.",
                NEGATIVE_HEADERS, service::listNegativeBalances,
                b -> List.of(b.accountNumber(), b.clientName(), b.balance().toPlainString()));
    }

    private List<String> cells(Transaction t) {
        return List.of(
                t.date().toLocalDate().format(DATE_FORMAT),
                t.type() == TransactionType.CREDIT ? "Depósito/crédito" : "Retirada/débito",
                t.value().toPlainString(),
                t.operationId().isPresent() ? "Compra ou venda" : "Feita à mão");
    }
}
