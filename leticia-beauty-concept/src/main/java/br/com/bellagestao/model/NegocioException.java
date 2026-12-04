package br.com.bellagestao.model;

/**
 * Violação de regra do domínio ou de validação. A mensagem é exibida ao usuário.
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}
