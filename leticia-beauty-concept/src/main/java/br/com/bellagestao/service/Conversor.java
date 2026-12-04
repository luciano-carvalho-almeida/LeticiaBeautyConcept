package br.com.bellagestao.service;


import br.com.bellagestao.model.NegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Converte o texto digitado nos formulários em números.
 * Aceita "1.234,56", "1234,56" e "1234.56".
 */
public final class Conversor {

    private Conversor() {
    }

    public static BigDecimal paraDecimal(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        String t = texto.trim().replace("R$", "").replace(" ", "");
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(t).setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException e) {
            throw new NegocioException("Valor inválido no campo \"" + campo + "\".");
        }
    }

    public static int paraInteiro(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new NegocioException("Informe um número inteiro no campo \"" + campo + "\".");
        }
    }
}
