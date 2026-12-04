package br.com.bellagestao.repository;

import br.com.bellagestao.model.ItemVenda;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.model.Venda;
import jakarta.persistence.LockModeType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class VendaRepository extends RepositorioJpa<Venda> {

    private static final String SELECT_COMPLETO = "select distinct v from Venda v "
            + "left join fetch v.cliente left join fetch v.itens i left join fetch i.produto ";

    public VendaRepository() {
        super(Venda.class);
    }

    /**
     * Grava a venda e baixa o estoque de cada produto na MESMA transação:
     * se faltar estoque em qualquer item, nada é gravado.
     */
    public Venda registrar(Venda venda) {
        return emTransacao(em -> {
            for (ItemVenda item : venda.getItens()) {
                Produto atual = em.find(Produto.class, item.getProduto().getId(), LockModeType.PESSIMISTIC_WRITE);
                if (atual == null) {
                    throw new NegocioException("Produto \"" + item.getProduto().getNome() + "\" não existe mais.");
                }
                atual.baixarEstoque(item.getQuantidade());
                item.setProduto(atual);
            }
            if (venda.getCliente() != null) {
                venda.setCliente(em.find(Cliente.class, venda.getCliente().getId()));
            }
            em.persist(venda);
            return venda;
        });
    }

    /** Vendas do período, com cliente e itens já carregados. */
    public List<Venda> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(em -> em.createQuery(SELECT_COMPLETO
                        + "where v.dataHora >= :ini and v.dataHora < :fim order by v.dataHora desc", Venda.class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getResultList());
    }

    public List<Venda> listarPorCliente(Long clienteId) {
        return consultar(em -> em.createQuery(SELECT_COMPLETO
                        + "where v.cliente.id = :id order by v.dataHora desc", Venda.class)
                .setParameter("id", clienteId)
                .getResultList());
    }

    /** Relatório: [quantidade de vendas, faturamento, descontos] do período. */
    public Object[] totaisDoPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(em -> em.createQuery(
                        "select count(v), sum(v.total), sum(v.desconto) from Venda v "
                                + "where v.dataHora >= :ini and v.dataHora < :fim", Object[].class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getSingleResult());
    }

    /** Relatório: quantidade de itens (unidades) vendidos no período. */
    public long itensVendidos(LocalDate inicio, LocalDate fim) {
        Object total = consultar(em -> em.createQuery(
                        "select sum(i.quantidade) from ItemVenda i join i.venda v "
                                + "where v.dataHora >= :ini and v.dataHora < :fim")
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getSingleResult());
        return total == null ? 0 : ((Number) total).longValue();
    }

    /** Relatório: [forma de pagamento, quantidade de vendas, total]. */
    public List<Object[]> porFormaPagamento(LocalDate inicio, LocalDate fim) {
        return consultar(em -> em.createQuery(
                        "select v.formaPagamento, count(v), sum(v.total) from Venda v "
                                + "where v.dataHora >= :ini and v.dataHora < :fim "
                                + "group by v.formaPagamento order by sum(v.total) desc", Object[].class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getResultList());
    }

    /** Relatório: [nome da cliente, quantidade de compras, total gasto], maiores primeiro. */
    public List<Object[]> melhoresClientes(LocalDate inicio, LocalDate fim, int limite) {
        return consultar(em -> em.createQuery(
                        "select c.nome, count(v), sum(v.total) from Venda v join v.cliente c "
                                + "where v.dataHora >= :ini and v.dataHora < :fim "
                                + "group by c.nome order by sum(v.total) desc", Object[].class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .setMaxResults(limite)
                .getResultList());
    }

    public long contarNoPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(em -> em.createQuery(
                        "select count(v) from Venda v where v.dataHora >= :ini and v.dataHora < :fim", Long.class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getSingleResult());
    }

    public BigDecimal faturamentoNoPeriodo(LocalDate inicio, LocalDate fim) {
        return consultar(em -> paraDecimal(em.createQuery(
                        "select sum(v.total) from Venda v where v.dataHora >= :ini and v.dataHora < :fim")
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getSingleResult()));
    }

    /** Relatório: [nome do produto, quantidade vendida, valor vendido], do mais vendido ao menos vendido. */
    public List<Object[]> produtosMaisVendidos(LocalDate inicio, LocalDate fim) {
        return consultar(em -> em.createQuery(
                        "select p.nome, sum(i.quantidade), sum(i.precoUnitario * i.quantidade) "
                                + "from ItemVenda i join i.produto p join i.venda v "
                                + "where v.dataHora >= :ini and v.dataHora < :fim "
                                + "group by p.nome order by sum(i.quantidade) desc", Object[].class)
                .setParameter("ini", inicio.atStartOfDay())
                .setParameter("fim", fim.plusDays(1).atStartOfDay())
                .getResultList());
    }
}
