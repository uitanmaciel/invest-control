package br.com.investcontrol.presentation.operations;

import br.com.investcontrol.application.operations.OperationService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.operations.OperationDetail;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class OperationMenu {

    private static final String TITLE = "Compras e vendas";
    private static final String HINT = "Compras e vendas de ativos. O saldo e a posição são atualizados sozinhos.";
    private static final List<String> HEADERS = List.of(
            "Data", "Tipo", "Quantidade", "Ativo", "Preço por papel", "Total (R$)");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final List<String> OPTIONS = List.of(
            "Registrar uma compra ou venda",
            "Ver as compras e vendas de uma conta",
            "Voltar");

    private final Console console;
    private final OperationService service;
    private final AccountMenu accountMenu;
    private final AssetMenu assetMenu;

    public OperationMenu(Console console, OperationService service, AccountMenu accountMenu, AssetMenu assetMenu) {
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
                    case 0 -> register();
                    case 1 -> accountMenu.selectAccount().ifPresent(this::list);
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

    private void register() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        Optional<Asset> asset = assetMenu.select();
        if (asset.isEmpty()) {
            return;
        }
        int index = console.menu("Tipo da operação", "O que aconteceu na conta?",
                List.of("Compra", "Venda"));
        if (index < 0) {
            return;
        }
        OperationType type = index == 0 ? OperationType.BUY : OperationType.SELL;
        String quantity = console.read("Quantidade de papéis (ex.: 100)");
        String unitPrice = console.read("Preço por papel em reais (ex.: 35,50)");
        String date = console.read("Data da operação (dd/mm/aaaa)");
        service.register(account.get().id(), asset.get().id(), type, quantity, unitPrice, date);
        console.show("Operação registrada. Saldo e posição foram atualizados.");
    }

    private void list(Account account) {
        console.showPaged("Compras e vendas de " + account.number(), "Esta conta ainda não tem compras ou vendas.",
                HEADERS, page -> service.listByAccount(account.id(), page), this::cells);
    }

    private List<String> cells(OperationDetail o) {
        return List.of(
                o.date().format(DATE_FORMAT),
                o.type() == OperationType.BUY ? "Compra" : "Venda",
                String.valueOf(o.quantity()),
                o.ticker(),
                o.unitPrice().toPlainString(),
                o.totalValue().toPlainString());
    }
}
