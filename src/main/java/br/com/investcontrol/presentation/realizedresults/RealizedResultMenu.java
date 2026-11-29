package br.com.investcontrol.presentation.realizedresults;

import br.com.investcontrol.application.realizedresults.RealizedResultService;
import br.com.investcontrol.domain.accounts.Account;
import br.com.investcontrol.domain.realizedresults.AccountResult;
import br.com.investcontrol.domain.realizedresults.AssetResult;
import br.com.investcontrol.domain.realizedresults.RealizedResult;
import br.com.investcontrol.domain.shared.exceptions.BusinessException;
import br.com.investcontrol.presentation.accounts.AccountMenu;
import br.com.investcontrol.presentation.shared.Console;
import br.com.investcontrol.presentation.shared.InputCancelledException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RealizedResultMenu {

    private static final String TITLE = "Resultados";
    private static final String HINT = "Lucros e prejuízos das vendas já feitas. Mostra quanto você ganhou ou perdeu.";
    private static final List<String> HEADERS = List.of(
            "Data da venda", "Ativo", "Custo (R$)", "Lucro/prejuízo (R$)", "Rentabilidade");
    private static final List<String> ASSET_HEADERS = List.of(
            "Ativo", "Empresa", "Custo (R$)", "Lucro/prejuízo (R$)", "Rentabilidade");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu");
    private static final List<String> OPTIONS = List.of(
            "Ver os resultados de uma conta",
            "Ver o lucro ou prejuízo por ativo",
            "Voltar");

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
                switch (choice) {
                    case 0 -> accountMenu.selectAccount().ifPresent(this::show);
                    case 1 -> accountMenu.selectAccount().ifPresent(this::showByAsset);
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

    private void show(Account account) {
        showTotal(account);
        console.showPaged("Vendas com resultado da conta " + account.number(),
                "Esta conta ainda não tem vendas com resultado.", HEADERS,
                page -> service.listByAccount(account.id(), page), this::cells);
    }

    private void showByAsset(Account account) {
        showTotal(account);
        console.showPaged("Resultado por ativo da conta " + account.number(),
                "Esta conta ainda não tem vendas com resultado.", ASSET_HEADERS,
                page -> service.listByAsset(account.id(), page), this::assetCells);
    }

    private void showTotal(Account account) {
        AccountResult total = service.summaryByAccount(account.id());
        console.show("Resultado total da conta " + account.number() + ": R$ " + total.profitLoss()
                + " (" + percent(total.returnRate()) + ")");
    }

    private List<String> cells(RealizedResult r) {
        return List.of(
                r.resultDate().format(DATE_FORMAT),
                r.ticker(),
                r.costValue().toPlainString(),
                r.profitLoss().toPlainString(),
                percent(r.returnRate()));
    }

    private List<String> assetCells(AssetResult r) {
        return List.of(
                r.ticker(),
                r.companyName(),
                r.costValue().toPlainString(),
                r.profitLoss().toPlainString(),
                percent(r.returnRate()));
    }

    private static String percent(BigDecimal rate) {
        return rate.movePointRight(2).setScale(2, RoundingMode.HALF_UP).toPlainString() + "%";
    }
}
