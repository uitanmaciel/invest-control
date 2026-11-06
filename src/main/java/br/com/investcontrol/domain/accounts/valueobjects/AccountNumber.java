package br.com.investcontrol.domain.accounts.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class AccountNumber extends ValidatedText {

    private AccountNumber(String value) {
        super(value);
    }

    public static AccountNumber of(String value) {
        return new AccountNumber(requireText(value, 30, "O número da conta"));
    }
}
