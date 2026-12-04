package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidadorTest {

    @Test
    void cpfValidoNaoLancaExcecao() {
        assertDoesNotThrow(() -> Validador.cpf("123.456.789-09"));
    }

    @Test
    void cpfComDigitosRepetidosEhInvalido() {
        assertThrows(NegocioException.class, () -> Validador.cpf("111.111.111-11"));
    }

    @Test
    void cpfCurtoEhInvalido() {
        assertThrows(NegocioException.class, () -> Validador.cpf("123"));
    }

    @Test
    void cpfNuloEhInvalido() {
        assertThrows(NegocioException.class, () -> Validador.cpf(null));
    }

    @Test
    void emailValido() {
        assertDoesNotThrow(() -> Validador.email("a@b.co"));
    }

    @Test
    void emailSemArrobaEhInvalido() {
        assertThrows(NegocioException.class, () -> Validador.email("abaco.com"));
    }

    @Test
    void campoObrigatorioVazioLancaExcecao() {
        assertThrows(NegocioException.class, () -> Validador.obrigatorio("", "Nome"));
    }

    @Test
    void campoObrigatorioPreenchidoPassa() {
        assertDoesNotThrow(() -> Validador.obrigatorio("x", "Nome"));
    }

    @Test
    void somenteDigitosRemoveLetrasEPontos() {
        assertEquals("123", Validador.somenteDigitos("abc.123"));
    }
}
