package br.com.investcontrol.domain.clients.services;

/** Port implemented by infrastructure: the domain requires the protection but does not know how it is done. */
public interface CpfProtector {

    /** Always returns the same value for the same CPF, without allowing recovery of the original. */
    String protect(String cpf);
}
