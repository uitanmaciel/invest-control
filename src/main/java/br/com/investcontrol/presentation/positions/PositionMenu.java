package br.com.investcontrol.presentation.positions;

import br.com.investcontrol.application.positions.PositionService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.positions.Position;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.util.List;

public class PositionMenu {

    private static final String TITLE = "Posições";
    private static final String HINT = "O que a conta tem em carteira neste momento. Atualiza sozinho a cada compra ou venda.";
    private static final List<String> HEADERS = List.of("Ativo", "Quantidade", "Preço médio (R$)");
    private static final List<String> OPTIONS = List.of("Ver a carteira de uma conta", "Voltar");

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
                if (choice == 0) {
                    accountMenu.selectAccount().ifPresent(this::list);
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

    private List<String> cells(Position p) {
        return List.of(p.ticker(), String.valueOf(p.amount()), p.averagePrice().toPlainString());
    }
}
