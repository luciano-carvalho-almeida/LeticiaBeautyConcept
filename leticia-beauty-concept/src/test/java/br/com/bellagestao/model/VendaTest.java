package br.com.bellagestao.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VendaTest {

    private Produto creme;
    private Produto serum;
    private Venda venda;

    @BeforeEach
    void preparar() {
        Categoria categoria = new Categoria("Cremes");
        creme = new Produto("Creme X", categoria, new BigDecimal("40.00"), 5);
        creme.setId(1L);
        serum = new Produto("Sérum Y", categoria, new BigDecimal("60.00"), 2);
        serum.setId(2L);
        venda = new Venda();
    }

    @Test
    void calculaSubtotalETotal() {
        venda.adicionarItem(creme, 2);   // 80,00
        venda.adicionarItem(serum, 1);   // 60,00
        assertEquals(0, new BigDecimal("140.00").compareTo(venda.getSubtotal()));
        venda.aplicarDesconto(new BigDecimal("10.00"));
        assertEquals(0, new BigDecimal("130.00").compareTo(venda.getTotal()));
    }

    @Test
    void mesmoProdutoSomaQuantidade() {
        venda.adicionarItem(creme, 2);
        venda.adicionarItem(creme, 1);
        assertEquals(1, venda.getItens().size());
        assertEquals(3, venda.getQuantidadeItens());
    }

    @Test
    void naoVendeMaisQueOEstoque() {
        assertThrows(NegocioException.class, () -> venda.adicionarItem(serum, 3));
    }

    @Test
    void somaDeItensIguaisTambemRespeitaOEstoque() {
        venda.adicionarItem(serum, 2);
        assertThrows(NegocioException.class, () -> venda.adicionarItem(serum, 1));
    }

    @Test
    void quantidadeZeroEhInvalida() {
        assertThrows(NegocioException.class, () -> venda.adicionarItem(creme, 0));
    }

    @Test
    void descontoMaiorQueSubtotalEhInvalido() {
        venda.adicionarItem(creme, 1);
        assertThrows(NegocioException.class, () -> venda.aplicarDesconto(new BigDecimal("50.00")));
    }

    @Test
    void descontoNegativoEhInvalido() {
        venda.adicionarItem(creme, 1);
        assertThrows(NegocioException.class, () -> venda.aplicarDesconto(new BigDecimal("-1")));
    }

    @Test
    void removerItemRecalculaTotal() {
        venda.adicionarItem(creme, 1);
        venda.adicionarItem(serum, 1);
        venda.removerItem(venda.getItens().get(1));
        assertEquals(0, new BigDecimal("40.00").compareTo(venda.getTotal()));
    }
}
