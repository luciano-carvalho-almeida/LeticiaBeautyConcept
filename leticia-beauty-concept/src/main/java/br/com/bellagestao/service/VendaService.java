package br.com.bellagestao.service;

import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.FormaPagamento;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.repository.VendaRepository;
import br.com.bellagestao.util.Formatador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class VendaService {

    private final VendaRepository repositorio = new VendaRepository();

    /** Confirma a venda: valida, grava e baixa o estoque (tudo ou nada). */
    public Venda finalizar(Venda venda, Cliente cliente, FormaPagamento forma, BigDecimal desconto) {
        if (venda.getItens().isEmpty()) {
            throw new NegocioException("Adicione pelo menos um produto à venda.");
        }
        if (forma == null) {
            throw new NegocioException("Selecione a forma de pagamento.");
        }
        venda.setCliente(cliente);
        venda.setFormaPagamento(forma);
        venda.aplicarDesconto(desconto);
        venda.setDataHora(LocalDateTime.now());
        return repositorio.registrar(venda);
    }

    public List<Venda> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        return repositorio.listarPorPeriodo(inicio, fim);
    }

    public List<Object[]> produtosMaisVendidos(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        return repositorio.produtosMaisVendidos(inicio, fim);
    }

    /**
     * Relatório de vendas do período: totais, formas de pagamento, vendas por dia,
     * produtos mais vendidos e melhores clientes (consultas JPQL de agregação).
     */
    public ResumoVendas resumo(LocalDate inicio, LocalDate fim) {
        validarPeriodo(inicio, fim);
        Object[] totais = repositorio.totaisDoPeriodo(inicio, fim);
        return new ResumoVendas(inicio, fim,
                ((Number) totais[0]).longValue(), decimal(totais[1]), decimal(totais[2]),
                repositorio.itensVendidos(inicio, fim),
                linhas(repositorio.porFormaPagamento(inicio, fim)),
                agruparPorDia(repositorio.listarPorPeriodo(inicio, fim)),
                linhas(repositorio.produtosMaisVendidos(inicio, fim)),
                linhas(repositorio.melhoresClientes(inicio, fim, 10)));
    }

    /** Soma as vendas de cada dia (ordem cronológica). */
    public static List<ResumoVendas.Linha> agruparPorDia(List<Venda> vendas) {
        Map<LocalDate, long[]> quantidade = new TreeMap<>();
        Map<LocalDate, BigDecimal> valor = new TreeMap<>();
        for (Venda v : vendas) {
            LocalDate dia = v.getDataHora().toLocalDate();
            quantidade.computeIfAbsent(dia, d -> new long[1])[0]++;
            valor.merge(dia, v.getTotal(), BigDecimal::add);
        }
        List<ResumoVendas.Linha> lista = new ArrayList<>();
        for (LocalDate dia : valor.keySet()) {
            lista.add(new ResumoVendas.Linha(Formatador.data(dia), quantidade.get(dia)[0], valor.get(dia)));
        }
        return lista;
    }

    /** Converte as linhas [descrição, quantidade, valor] das consultas JPQL. */
    private static List<ResumoVendas.Linha> linhas(List<Object[]> resultado) {
        List<ResumoVendas.Linha> lista = new ArrayList<>();
        for (Object[] r : resultado) {
            lista.add(new ResumoVendas.Linha(String.valueOf(r[0]), ((Number) r[1]).longValue(), decimal(r[2])));
        }
        return lista;
    }

    private static BigDecimal decimal(Object o) {
        if (o == null) {
            return BigDecimal.ZERO;
        }
        return o instanceof BigDecimal b ? b : new BigDecimal(o.toString());
    }

    public long contarNoPeriodo(LocalDate inicio, LocalDate fim) {
        return repositorio.contarNoPeriodo(inicio, fim);
    }

    public BigDecimal faturamentoNoPeriodo(LocalDate inicio, LocalDate fim) {
        return repositorio.faturamentoNoPeriodo(inicio, fim);
    }

    private static void validarPeriodo(LocalDate inicio, LocalDate fim) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new NegocioException("Informe um período válido.");
        }
    }
}
