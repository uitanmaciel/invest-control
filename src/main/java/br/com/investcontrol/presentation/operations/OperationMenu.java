package br.com.investcontrol.presentation.operations;

import br.com.investcontrol.application.operations.OperationService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.assets.Asset;
import br.com.investcontrol.domain.operations.Operation;
import br.com.investcontrol.domain.operations.enums.OperationType;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.assets.AssetMenu;
import br.com.investcontrol.presentation.shared.Console;

import java.util.Optional;

public class OperationMenu {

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
            console.show("\n=== Operações ===");
            console.show("1) Registrar compra ou venda");
            console.show("2) Listar operações de uma conta");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> register();
                    case 2 -> accountMenu.selectAccount().ifPresent(this::list);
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

    private void register() {
        Optional<Account> account = accountMenu.selectAccount();
        if (account.isEmpty()) {
            return;
        }
        Optional<Asset> asset = assetMenu.select();
        if (asset.isEmpty()) {
            return;
        }
        console.show("Tipo: 1) Compra  2) Venda");
        OperationType type = switch (console.readOption("Tipo")) {
            case 1 -> OperationType.BUY;
            case 2 -> OperationType.SELL;
            default -> throw new BusinessException("Tipo de operação inválido.");
        };
        String quantity = console.read("Quantidade");
        String unitPrice = console.read("Preço unitário");
        String date = console.read("Data (dd/mm/aaaa)");
        service.register(account.get().id(), asset.get().id(), type, quantity, unitPrice, date);
        console.show("Operação registrada. Movimentação e posição atualizadas.");
    }

    private void list(Account account) {
        console.showPaged("A conta não possui operações.",
                page -> service.listByAccount(account.id(), page), OperationService.PAGE_SIZE, this::describe);
    }

    private String describe(Operation o) {
        String side = o.type() == OperationType.BUY ? "Compra" : "Venda";
        return o.date() + " | " + side + " | " + o.quantity() + " x " + assetMenu.label(o.assetId())
                + " @ " + o.unitPrice();
    }
}
