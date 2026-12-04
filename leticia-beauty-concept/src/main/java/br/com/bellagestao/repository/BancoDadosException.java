package br.com.bellagestao.repository;

/**
 * Falha de acesso ao banco de dados (conexão, SQL, restrições).
 */
public class BancoDadosException extends RuntimeException {

    public BancoDadosException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
