package br.com.bellagestao.service;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Validações das ações rápidas da tela de Produtos (barradas antes de chegar ao banco).
 */
class ProdutoServiceTest {

    private final ProdutoService service = new ProdutoService();

    private Produto produtoSalvo() {
        Produto p = new Produto("Creme X", new Categoria("Cremes"), new BigDecimal("40.00"), 5);
        p.setId(1L);
        return p;
    }

    @Test
    void ajustarEstoqueSemProdutoSelecionado() {
        assertThrows(NegocioException.class, () -> service.ajustarEstoque(null, 1, true));
    }

    @Test
    void ajustarEstoqueComQuantidadeZero() {
        assertThrows(NegocioException.class, () -> service.ajustarEstoque(produtoSalvo(), 0, true));
    }

    @Test
    void precoDeVendaZeradoEhInvalido() {
        assertThrows(NegocioException.class, () ->
                service.alterarPrecos(produtoSalvo(), new BigDecimal("10.00"), BigDecimal.ZERO));
    }

    @Test
    void precoNegativoEhInvalido() {
        assertThrows(NegocioException.class, () ->
                service.alterarPrecos(produtoSalvo(), new BigDecimal("-1"), new BigDecimal("40.00")));
    }

    @Test
    void produtoNaoSalvoNaoPodeTerPrecoAlterado() {
        Produto novo = new Produto("Novo", new Categoria("Cremes"), new BigDecimal("40.00"), 5);
        assertThrows(NegocioException.class, () ->
                service.alterarPrecos(novo, BigDecimal.ONE, new BigDecimal("40.00")));
    }
}
