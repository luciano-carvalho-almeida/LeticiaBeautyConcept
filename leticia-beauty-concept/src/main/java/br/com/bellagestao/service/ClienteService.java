package br.com.bellagestao.service;

import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.ItemVenda;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.repository.AgendamentoRepository;
import br.com.bellagestao.repository.ClienteRepository;
import br.com.bellagestao.repository.VendaRepository;
import br.com.bellagestao.util.Formatador;

import java.math.BigDecimal;
import java.util.List;

public class ClienteService extends PessoaService<Cliente> {

    private final VendaRepository vendaRepository = new VendaRepository();
    private final AgendamentoRepository agendamentoRepository = new AgendamentoRepository();

    public ClienteService() {
        super(new ClienteRepository());
    }

    @Override
    protected void validarEspecifico(Cliente cliente) {
        Validador.obrigatorio(cliente.getTelefone(), "Telefone");
    }

    @Override
    protected String mensagemVinculos() {
        return "possui agendamentos ou compras e não pode ser excluído(a).";
    }

    /** Texto com as compras e os atendimentos do cliente (mais recentes primeiro). */
    public String historico(Cliente cliente) {
        StringBuilder sb = new StringBuilder("COMPRAS\n");
        List<Venda> vendas = vendaRepository.listarPorCliente(cliente.getId());
        if (vendas.isEmpty()) {
            sb.append("  Nenhuma compra registrada.\n");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Venda v : vendas) {
            sb.append("  ").append(Formatador.dataHora(v.getDataHora())).append("  •  ")
                    .append(v.getFormaPagamento()).append("  •  ").append(Formatador.moeda(v.getTotal())).append('\n');
            for (ItemVenda i : v.getItens()) {
                sb.append("      ").append(i.getQuantidade()).append(" x ").append(i.getProduto().getNome()).append('\n');
            }
            total = total.add(v.getTotal());
        }
        if (!vendas.isEmpty()) {
            sb.append("  Total comprado: ").append(Formatador.moeda(total)).append('\n');
        }
        sb.append("\nATENDIMENTOS\n");
        List<Agendamento> atendimentos = agendamentoRepository.listarPorCliente(cliente.getId());
        if (atendimentos.isEmpty()) {
            sb.append("  Nenhum atendimento registrado.\n");
        }
        for (Agendamento a : atendimentos) {
            sb.append("  ").append(Formatador.dataHora(a.getDataHora())).append("  •  ")
                    .append(a.getServico().getNome()).append("  •  ").append(a.getProfissional().getNome())
                    .append("  •  ").append(a.getStatus()).append('\n');
        }
        return sb.toString();
    }

    public long contar() {
        return repositorio.contar();
    }
}
