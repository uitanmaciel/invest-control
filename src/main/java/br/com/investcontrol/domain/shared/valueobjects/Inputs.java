package br.com.investcontrol.domain.shared.valueobjects;

import br.com.investcontrol.domain.shared.exceptions.BusinessException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Parses numbers and dates typed by the user. Invalid input raises BusinessException. */
public final class Inputs {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Inputs() { }

    public static int positiveInt(String value, String label) {
        int number;
        try {
            number = Integer.parseInt(requireFilled(value, label));
        } catch (NumberFormatException e) {
            throw new BusinessException(label + " deve ser um número inteiro.");
        }
        if (number <= 0) {
            throw new BusinessException(label + " deve ser maior que zero.");
        }
        return number;
    }

    /** Accepts a comma or a dot as decimal separator. */
    public static BigDecimal positiveDecimal(String value, int maxScale, String label) {
        BigDecimal number;
        try {
            number = new BigDecimal(requireFilled(value, label).replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new BusinessException(label + " deve ser um número válido.");
        }
        if (number.signum() <= 0) {
            throw new BusinessException(label + " deve ser maior que zero.");
        }
        if (number.stripTrailingZeros().scale() > maxScale) {
            throw new BusinessException(label + " deve ter no máximo " + maxScale + " casas decimais.");
        }
        return number;
    }

    /** Dates are typed as dd/MM/yyyy. */
    public static LocalDate date(String value, String label) {
        try {
            return LocalDate.parse(requireFilled(value, label), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new BusinessException(label + " deve estar no formato dd/MM/aaaa.");
        }
    }

    private static String requireFilled(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(label + " é obrigatório.");
        }
        return value.trim();
    }
}
