package br.com.investcontrol.domain.shared.valueobjects;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;

/** Base of value objects wrapping a required text with a maximum length. */
public abstract class ValidatedText {

    private final String value;

    protected ValidatedText(String value) {
        this.value = value;
    }

    /** Trims the text and rejects blank text or text longer than the limit. */
    protected static String requireText(String value, int maxLength, String label) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(label + " é obrigatório.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessException(label + " deve ter no máximo " + maxLength + " caracteres.");
        }
        return trimmed;
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        return other != null && getClass() == other.getClass() && value.equals(((ValidatedText) other).value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }

    @Override
    public String toString() {
        return value;
    }
}
