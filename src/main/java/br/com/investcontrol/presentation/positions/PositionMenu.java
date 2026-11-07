package br.com.investcontrol.presentation.positions;

import br.com.investcontrol.application.positions.PositionService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;


public class PositionMenu {

    private final Console console;
    private final PositionService service;
    private final AccountMenu accountMenu;

    public PositionMenu(Console console, PositionService service, AccountMenu accountMenu) {
        this.console = console;
        this.service = service;
        this.accountMenu = accountMenu;
    }

    public void run() {
        while (true) {
            console.show("\n=== Posições ===");
            console.show("1) Listar posições de uma conta");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> accountMenu.selectAccount().ifPresent(this::list);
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

    private void list(Account account) {
        console.showPaged("A conta não possui posições.",
                page -> service.listByAccount(account.id(), page), PositionService.PAGE_SIZE, this::describe);
    }

    private String describe(Position p) {
        return p.ticker() + " | Quantidade " + p.amount() + " | Preço médio " + p.averagePrice();
    }
}
