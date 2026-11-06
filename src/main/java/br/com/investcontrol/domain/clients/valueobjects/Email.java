package br.com.investcontrol.domain.clients.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class Email extends ValidatedText {

    private Email(String value) {
        super(value);
    }

    public static Email of(String value) {
        return new Email(requireText(value, 100, "O e-mail"));
    }
}
