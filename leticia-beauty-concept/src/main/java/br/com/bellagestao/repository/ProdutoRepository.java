package br.com.bellagestao.repository;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ProdutoRepository extends RepositorioJpa<Produto> {

    public ProdutoRepository() {
        super(Produto.class);
    }

    /** Pesquisa por nome/marca e filtra por categoria (ambos opcionais). */
    public List<Produto> pesquisar(String texto, Categoria categoria) {
        StringBuilder jpql = new StringBuilder("select p from Produto p where 1 = 1");
        boolean temTexto = texto != null && !texto.isBlank();
        if (temTexto) {
            jpql.append(" and (lower(p.nome) like :texto or lower(p.marca) like :texto)");
        }
        if (categoria != null) {
            jpql.append(" and p.categoria.id = :categoria");
        }
        jpql.append(" order by p.nome");
        return consultar(em -> {
            TypedQuery<Produto> q = em.createQuery(jpql.toString(), Produto.class);
            if (temTexto) {
                q.setParameter("texto", "%" + texto.trim().toLowerCase() + "%");
            }
            if (categoria != null) {
                q.setParameter("categoria", categoria.getId());
            }
            return q.getResultList();
        });
    }

    public List<Produto> listarEstoqueBaixo() {
        return consultar(em -> em.createQuery(
                "select p from Produto p where p.quantidadeEstoque <= p.estoqueMinimo order by p.quantidadeEstoque",
                Produto.class).getResultList());
    }

    public long contarEstoqueBaixo() {
        return consultar(em -> em.createQuery(
                "select count(p) from Produto p where p.quantidadeEstoque <= p.estoqueMinimo", Long.class)
                .getSingleResult());
    }

    /** Produtos que vencem entre hoje e hoje + dias (não inclui os já vencidos). */
    public List<Produto> listarProximosDoVencimento(int dias) {
        return consultar(em -> em.createQuery(
                        "select p from Produto p "
                                + "where p.dataValidade is not null "
                                + "and p.dataValidade >= :hoje "
                                + "and p.dataValidade <= :limite "
                                + "order by p.dataValidade", Produto.class)
                .setParameter("hoje", LocalDate.now())
                .setParameter("limite", LocalDate.now().plusDays(dias))
                .getResultList());
    }

    /** Produtos com validade anterior a hoje. */
    public List<Produto> listarVencidos() {
        return consultar(em -> em.createQuery(
                        "select p from Produto p "
                                + "where p.dataValidade is not null "
                                + "and p.dataValidade < :hoje "
                                + "order by p.dataValidade", Produto.class)
                .setParameter("hoje", LocalDate.now())
                .getResultList());
    }

    /** Produtos disponíveis para venda. */
    public List<Produto> listarComEstoque() {
        return consultar(em -> em.createQuery(
                "select p from Produto p where p.quantidadeEstoque > 0 order by p.nome", Produto.class)
                .getResultList());
    }

    public boolean possuiVendas(Long id) {
        return consultar(em -> em.createQuery(
                        "select count(i) from ItemVenda i where i.produto.id = :id", Long.class)
                .setParameter("id", id).getSingleResult()) > 0;
    }

    /** Entrada (true) ou saída (false) de estoque, lendo o valor atual do banco na mesma transação. */
    public Produto ajustarEstoque(Long produtoId, int quantidade, boolean entrada) {
        return emTransacao(em -> {
            Produto p = em.find(Produto.class, produtoId, LockModeType.PESSIMISTIC_WRITE);
            if (p == null) {
                throw new NegocioException("Produto não encontrado.");
            }
            if (entrada) {
                p.adicionarEstoque(quantidade);
            } else {
                p.baixarEstoque(quantidade);
            }
            return p;
        });
    }

    /** Altera somente os preços do produto. */
    public Produto alterarPrecos(Long produtoId, BigDecimal precoCusto, BigDecimal precoVenda) {
        return emTransacao(em -> {
            Produto p = em.find(Produto.class, produtoId);
            if (p == null) {
                throw new NegocioException("Produto não encontrado.");
            }
            p.setPrecoCusto(precoCusto);
            p.setPrecoVenda(precoVenda);
            return p;
        });
    }
}
