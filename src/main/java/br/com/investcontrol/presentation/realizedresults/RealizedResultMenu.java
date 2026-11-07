package br.com.investcontrol.presentation.realizedresults;

import br.com.investcontrol.application.realizedresults.RealizedResultService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;


public class RealizedResultMenu {

    private final Console console;
    private final RealizedResultService service;
    private final AccountMenu accountMenu;

    public RealizedResultMenu(Console console, RealizedResultService service, AccountMenu accountMenu) {
        this.console = console;
        this.service = service;
        this.accountMenu = accountMenu;
    }

    public void run() {
        while (true) {
            console.show("\n=== Resultados realizados ===");
            console.show("1) Ver resultados de uma conta");
            console.show("0) Voltar");
            try {
                switch (console.readOption("Opção")) {
                    case 1 -> accountMenu.selectAccount().ifPresent(this::show);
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

    private void show(Account account) {
        console.show("Resultado total: " + service.totalByAccount(account.id()));
        console.showPaged("Nenhum resultado realizado.",
                page -> service.listByAccount(account.id(), page), RealizedResultService.PAGE_SIZE, this::describe);
    }

    private String describe(RealizedResult r) {
        return r.resultDate() + " | " + r.ticker() + " | Custo " + r.costValue()
                + " | Lucro/prejuízo " + r.profitLoss() + " | Rentabilidade " + r.returnRate();
    }
}
