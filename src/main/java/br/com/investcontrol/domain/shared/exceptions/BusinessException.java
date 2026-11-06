package br.com.investcontrol.domain.shared.exceptions;

/** Error whose message is safe to show to the user. */
public class BusinessException extends RuntimeException {
    public BusinessException(String mensagem) {
        super(mensagem);
    }
}
