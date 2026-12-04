package br.com.bellagestao.repository;

import br.com.bellagestao.config.JPAUtil;
import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.CategoriaService;
import br.com.bellagestao.service.ClienteService;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de integração com JPA/Hibernate de verdade, usando H2 em memória
 * (configurado em src/test/resources/database.properties).
 */
class RepositorioIntegracaoTest {

    private final CategoriaRepository categoriaRepository = new CategoriaRepository();
    private final ProdutoRepository produtoRepository = new ProdutoRepository();
    private final ClienteService clienteService = new ClienteService();
    private final CategoriaService categoriaService = new CategoriaService();

    @AfterAll
    static void fechar() {
        JPAUtil.fechar();
    }

    @Test
    void salvaEBuscaCategoriaProdutoECliente() {
        Categoria categoria = categoriaRepository.salvar(new Categoria("Cremes teste"));
        Produto produto = produtoRepository.salvar(
                new Produto("Creme X", categoria, new BigDecimal("39.90"), 5));
        Cliente cliente = clienteService.salvar(
                new Cliente("Ana Teste", "529.982.247-25", "62999990000", null, null));

        assertNotNull(produto.getId());
        assertEquals("Creme X", produtoRepository.buscarPorId(produto.getId()).orElseThrow().getNome());
        assertEquals("Cremes teste", produtoRepository.buscarPorId(produto.getId()).orElseThrow().getCategoria().getNome());
        assertTrue(clienteService.pesquisar("Ana").stream().anyMatch(c -> c.getId().equals(cliente.getId())));
    }

    @Test
    void naoExcluiCategoriaComProduto() {
        Categoria categoria = categoriaRepository.salvar(new Categoria("Séruns teste"));
        produtoRepository.salvar(new Produto("Sérum Y", categoria, new BigDecimal("59.90"), 2));
        assertThrows(NegocioException.class, () -> categoriaService.excluir(categoria));
    }

    @Test
    void naoAceitaCpfDuplicado() {
        clienteService.salvar(new Cliente("Bia Teste", "123.456.789-09", "62988887777", null, null));
        assertThrows(NegocioException.class, () ->
                clienteService.salvar(new Cliente("Outra Bia", "12345678909", "62911112222", null, null)));
    }
}
