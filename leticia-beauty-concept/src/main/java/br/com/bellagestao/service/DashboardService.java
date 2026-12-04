package br.com.bellagestao.service;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.Produto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Reúne os indicadores da tela inicial (dados reais do PostgreSQL).
 */
public class DashboardService {

    public record Resumo(long clientes, long produtos, long estoqueBaixo, long servicosAtivos,
                         long agendamentosFuturos, long vendasMes, BigDecimal faturamentoMes,
                         List<Agendamento> proximosAgendamentos,
                         List<Produto> produtosEstoqueBaixo) {
    }

    private final ClienteService clienteService = new ClienteService();
    private final ProdutoService produtoService = new ProdutoService();
    private final ServicoService servicoService = new ServicoService();
    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final VendaService vendaService = new VendaService();

    public Resumo carregar() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicioMes = hoje.withDayOfMonth(1);
        LocalDate fimMes = hoje.withDayOfMonth(hoje.lengthOfMonth());
        return new Resumo(
                clienteService.contar(),
                produtoService.contar(),
                produtoService.contarEstoqueBaixo(),
                servicoService.contarAtivos(),
                agendamentoService.contarFuturos(),
                vendaService.contarNoPeriodo(inicioMes, fimMes),
                vendaService.faturamentoNoPeriodo(inicioMes, fimMes),
                agendamentoService.listarProximos(10),
                produtoService.listarEstoqueBaixo());
    }
}
