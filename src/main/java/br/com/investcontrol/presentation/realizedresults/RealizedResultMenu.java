package br.com.investcontrol.presentation.realizedresults;

import br.com.investcontrol.application.realizedresults.RealizedResultService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class RealizedResultMenu {

    private static final String TITLE = "Resultados";
    private static final String HINT = "Lucros e prejuízos das vendas já feitas. Mostra quanto você ganhou ou perdeu.";
    private static final List<String> HEADERS = List.of(
            "Data da venda", "Ativo", "Custo (R$)", "Lucro/prejuízo (R$)", "Rentabilidade");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final List<String> OPTIONS = List.of("Ver os resultados de uma conta", "Voltar");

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
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                if (choice == 0) {
                    accountMenu.selectAccount().ifPresent(this::show);
                }
            } catch (BusinessException e) {
                console.show(e.getMessage());
            } catch (InputCancelledException e) {
                // back to the menu
            }
        }
    }

    private void show(Account account) {
        console.show("Resultado total da conta " + account.number() + ": R$ "
                + service.totalByAccount(account.id()));
        console.showPaged("Vendas com resultado da conta " + account.number(),
                "Esta conta ainda não tem vendas com resultado.", HEADERS,
                page -> service.listByAccount(account.id(), page), this::cells);
    }

    private List<String> cells(RealizedResult r) {
        return List.of(
                r.resultDate().format(DATE_FORMAT),
                r.ticker(),
                r.costValue().toPlainString(),
                r.profitLoss().toPlainString(),
                r.returnRate().toPlainString());
    }
}
