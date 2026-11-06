package br.com.investcontrol.domain.clients.valueobjects;

import br.com.investcontrol.domain.clients.services.CpfProtector;
import br.com.investcontrol.domain.shared.valueobjects.ValidatedText;

/** Already protected CPF: the domain never keeps the CPF in plain text. */
public final class ProtectedCpf extends ValidatedText {

    private ProtectedCpf(String value) {
        super(value);
    }

    public static ProtectedCpf of(String cpf, CpfProtector protector) {
        return new ProtectedCpf(requireText(protector.protect(requireText(cpf, 255, "O CPF")), 255, "O CPF"));
    }

    /** Rebuilds the value from what is already stored. */
    public static ProtectedCpf restore(String protectedValue) {
        return new ProtectedCpf(protectedValue);
    }
}
