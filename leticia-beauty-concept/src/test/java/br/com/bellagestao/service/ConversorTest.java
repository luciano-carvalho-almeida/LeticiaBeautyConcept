package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConversorTest {

    @Test
    void decimalNoFormatoBrasileiro() {
        assertEquals(new BigDecimal("1234.56"), Conversor.paraDecimal("1.234,56", "x"));
    }

    @Test
    void decimalComPonto() {
        assertEquals(new BigDecimal("1234.56"), Conversor.paraDecimal("1234.56", "x"));
    }

    @Test
    void decimalComSimboloDeReal() {
        assertEquals(new BigDecimal("50.00"), Conversor.paraDecimal("R$ 50,00", "x"));
    }

    @Test
    void decimalVazioViraZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(Conversor.paraDecimal("", "x")));
    }

    @Test
    void decimalInvalidoLancaExcecao() {
        assertThrows(NegocioException.class, () -> Conversor.paraDecimal("abc", "x"));
    }

    @Test
    void inteiroValido() {
        assertEquals(42, Conversor.paraInteiro("42", "x"));
    }

    @Test
    void inteiroInvalidoLancaExcecao() {
        assertThrows(NegocioException.class, () -> Conversor.paraInteiro("abc", "x"));
    }
}
