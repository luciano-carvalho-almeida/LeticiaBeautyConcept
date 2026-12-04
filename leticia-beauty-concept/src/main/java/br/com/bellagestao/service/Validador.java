package br.com.bellagestao.service;


import br.com.bellagestao.model.NegocioException;
import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Validações reutilizadas pelos services. Lançam NegocioException com
 * mensagem pronta para o usuário.
 */
public final class Validador {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private Validador() {
    }

    public static void obrigatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new NegocioException("O campo \"" + campo + "\" é obrigatório.");
        }
    }

    public static void obrigatorio(Object valor, String campo) {
        if (valor == null) {
            throw new NegocioException("O campo \"" + campo + "\" é obrigatório.");
        }
    }

    public static void naoNegativo(BigDecimal valor, String campo) {
        obrigatorio(valor, campo);
        if (valor.signum() < 0) {
            throw new NegocioException("O campo \"" + campo + "\" não pode ser negativo.");
        }
    }

    public static void naoNegativo(int valor, String campo) {
        if (valor < 0) {
            throw new NegocioException("O campo \"" + campo + "\" não pode ser negativo.");
        }
    }

    public static void email(String email) {
        if (email != null && !email.isBlank() && !EMAIL.matcher(email.trim()).matches()) {
            throw new NegocioException("E-mail inválido.");
        }
    }

    public static String somenteDigitos(String texto) {
        return texto == null ? "" : texto.replaceAll("\\D", "");
    }

    /** Valida os dígitos verificadores do CPF. */
    public static void cpf(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.chars().distinct().count() == 1 || !digitosConferem(d)) {
            throw new NegocioException("CPF inválido.");
        }
    }

    private static boolean digitosConferem(String d) {
        for (int pos = 9; pos <= 10; pos++) {
            int soma = 0;
            for (int i = 0; i < pos; i++) {
                soma += (d.charAt(i) - '0') * (pos + 1 - i);
            }
            int dv = 11 - (soma % 11);
            if (dv >= 10) {
                dv = 0;
            }
            if (dv != d.charAt(pos) - '0') {
                return false;
            }
        }
        return true;
    }
}
