package br.com.investcontrol.domain.assets.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class Ticker extends ValidatedText {

    private Ticker(String value) {
        super(value);
    }

    public static Ticker of(String value) {
        return new Ticker(requireText(value, 20, "O ticker").toUpperCase());
    }
}
