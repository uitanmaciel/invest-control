package br.com.investcontrol.domain.assets.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class CompanyName extends ValidatedText {

    private CompanyName(String value) {
        super(value);
    }

    public static CompanyName of(String value) {
        return new CompanyName(requireText(value, 100, "O nome da empresa"));
    }
}
