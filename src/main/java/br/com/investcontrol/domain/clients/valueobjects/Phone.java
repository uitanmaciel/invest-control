package br.com.investcontrol.domain.clients.valueobjects;

import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

public final class Phone extends ValidatedText {

    private Phone(String value) {
        super(value);
    }

    /** The phone is optional: blank text means "no phone" and returns null. */
    public static Phone ofNullable(String value) {
        return value == null || value.isBlank() ? null : new Phone(requireText(value, 20, "O telefone"));
    }
}
