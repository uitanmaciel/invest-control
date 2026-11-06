package br.com.investcontrol.domain.clients.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class Name extends ValidatedText {

    private Name(String value) {
        super(value);
    }

    public static Name of(String value) {
        return new Name(requireText(value, 100, "O nome"));
    }
}
