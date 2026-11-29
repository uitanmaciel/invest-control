package br.com.investcontrol.presentation.positions;

import br.com.investcontrol.application.positions.PositionService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.positions.PortfolioSummary;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.positions.enums.PositionSide;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.util.List;

public class PositionMenu {

    private static final String TITLE = "Posições";
    private static final String HINT = "O que a conta tem em carteira neste momento. Atualiza sozinho a cada compra ou venda.";
    private static final List<String> HEADERS = List.of(
            "Ativo", "Situação", "Quantidade", "Preço médio (R$)", "Custo total (R$)");
    private static final List<String> OPTIONS = List.of(
            "Ver a carteira de uma conta",
            "Ver o resumo da carteira de uma conta",
            "Voltar");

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
            int choice = console.menu(TITLE, HINT, OPTIONS);
            if (choice < 0 || choice == OPTIONS.size() - 1) {
                return;
            }
            try {
                switch (choice) {
                    case 0 -> accountMenu.selectAccount().ifPresent(this::list);
                    case 1 -> accountMenu.selectAccount().ifPresent(this::summary);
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

    private void list(Account account) {
        console.showPaged("Carteira da conta " + account.number(), "Esta conta não tem ativos em carteira.",
                HEADERS, page -> service.listByAccount(account.id(), page), this::cells);
    }

    private void summary(Account account) {
        PortfolioSummary summary = service.summaryByAccount(account.id());
        console.show("Resumo da conta " + account.number()
                + ": ativos em carteira: " + summary.assetsCount()
                + "  |  custo da carteira: R$ " + summary.investedCost()
                + "  |  saldo em dinheiro: R$ " + summary.balance());
    }

    private List<String> cells(Position p) {
        return List.of(
                p.ticker(),
                p.side() == PositionSide.LONG ? "Comprada" : "Vendida",
                String.valueOf(p.amount()),
                p.averagePrice().toPlainString(),
                p.totalCost().toPlainString());
    }
}
