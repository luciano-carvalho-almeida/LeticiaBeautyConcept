package br.com.bellagestao.service;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.repository.ProdutoRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProdutoService {

    public static final int DIAS_ALERTA_VENCIMENTO = 30;

    private final ProdutoRepository repositorio = new ProdutoRepository();

    public List<Produto> pesquisar(String texto, Categoria categoria) {
        return repositorio.pesquisar(texto, categoria);
    }

    public List<Produto> listarEstoqueBaixo() {
        return repositorio.listarEstoqueBaixo();
    }

    public List<Produto> listarProximosDoVencimento() {
        return repositorio.listarProximosDoVencimento(DIAS_ALERTA_VENCIMENTO);
    }

    public List<Produto> listarComEstoque() {
        return repositorio.listarComEstoque();
    }

    public List<Produto> listarVencidos() {
        return repositorio.listarVencidos();
    }

    /** Recarrega o produto do banco (valores atuais de estoque e preço). */
    public Produto buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Produto não encontrado. Atualize a lista."));
    }

    /** Entrada ou saída rápida de estoque para o produto selecionado. */
    public Produto ajustarEstoque(Produto p, int quantidade, boolean entrada) {
        if (p == null || p.isNova()) {
            throw new NegocioException("Selecione um produto na tabela.");
        }
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
        return repositorio.ajustarEstoque(p.getId(), quantidade, entrada);
    }

    /** Alteração rápida de preços. */
    public Produto alterarPrecos(Produto p, BigDecimal precoCusto, BigDecimal precoVenda) {
        if (p == null || p.isNova()) {
            throw new NegocioException("Selecione um produto na tabela.");
        }
        Validador.naoNegativo(precoCusto, "Preço de custo");
        Validador.naoNegativo(precoVenda, "Preço de venda");
        if (precoVenda.signum() == 0) {
            throw new NegocioException("Informe o preço de venda.");
        }
        return repositorio.alterarPrecos(p.getId(), precoCusto, precoVenda);
    }

    public Produto salvar(Produto p) {
        Validador.obrigatorio(p.getNome(), "Nome");
        Validador.obrigatorio(p.getCategoria(), "Categoria");
        Validador.naoNegativo(p.getPrecoCusto(), "Preço de custo");
        Validador.naoNegativo(p.getPrecoVenda(), "Preço de venda");
        Validador.naoNegativo(p.getQuantidadeEstoque(), "Estoque");
        Validador.naoNegativo(p.getEstoqueMinimo(), "Estoque mínimo");
        if (p.getPrecoVenda().signum() == 0) {
            throw new NegocioException("Informe o preço de venda.");
        }
        if (p.isNova() && p.getDataValidade() != null && p.getDataValidade().isBefore(LocalDate.now())) {
            throw new NegocioException("A data de validade já passou.");
        }
        p.setNome(p.getNome().trim());
        return repositorio.salvar(p);
    }

    public void excluir(Produto p) {
        if (p == null || p.isNova()) {
            throw new NegocioException("Selecione um produto na tabela.");
        }
        if (repositorio.possuiVendas(p.getId())) {
            throw new NegocioException("Este produto já foi vendido e não pode ser excluído (o histórico de vendas seria perdido).");
        }
        repositorio.remover(p.getId());
    }

    public long contar() {
        return repositorio.contar();
    }

    public long contarEstoqueBaixo() {
        return repositorio.contarEstoqueBaixo();
    }
}
