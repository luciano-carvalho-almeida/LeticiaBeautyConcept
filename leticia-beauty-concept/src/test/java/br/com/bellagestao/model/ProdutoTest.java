package br.com.bellagestao.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProdutoTest {

    private Produto produto(int quantidade, int minimo) {
        Produto p = new Produto("Sérum C", new Categoria("Séruns"), new BigDecimal("89.90"), quantidade);
        p.setEstoqueMinimo(minimo);
        return p;
    }

    @Test
    void estoqueZeradoComMinimoZeroEhBaixo() {
        assertTrue(produto(0, 0).isEstoqueBaixo());
    }

    @Test
    void abaixoDoMinimoEhBaixo() {
        assertTrue(produto(5, 10).isEstoqueBaixo());
    }

    @Test
    void acimaDoMinimoNaoEhBaixo() {
        assertFalse(produto(10, 5).isEstoqueBaixo());
    }

    @Test
    void venceEm10DiasEstaProximoDoVencimento() {
        Produto p = produto(10, 1);
        p.setDataValidade(LocalDate.now().plusDays(10));
        assertTrue(p.isProximoDoVencimento(30));
    }

    @Test
    void venceEm40DiasNaoEstaProximo() {
        Produto p = produto(10, 1);
        p.setDataValidade(LocalDate.now().plusDays(40));
        assertFalse(p.isProximoDoVencimento(30));
    }

    @Test
    void baixarEstoqueDiminuiAQuantidade() {
        Produto p = produto(10, 1);
        p.baixarEstoque(3);
        assertEquals(7, p.getQuantidadeEstoque());
    }

    @Test
    void entradaDeEstoqueSomaAQuantidade() {
        Produto p = produto(10, 1);
        p.adicionarEstoque(5);
        assertEquals(15, p.getQuantidadeEstoque());
    }

    @Test
    void entradaNegativaEhInvalida() {
        assertThrows(NegocioException.class, () -> produto(10, 1).adicionarEstoque(-5));
    }

    @Test
    void naoBaixaMaisQueOEstoque() {
        assertThrows(NegocioException.class, () -> produto(10, 1).baixarEstoque(11));
    }

    @Test
    void naoBaixaQuantidadeZero() {
        assertThrows(NegocioException.class, () -> produto(10, 1).baixarEstoque(0));
    }

    @Test
    void semValidadeNuncaEstaProximo() {
        assertFalse(produto(10, 1).isProximoDoVencimento(30));
    }
}
