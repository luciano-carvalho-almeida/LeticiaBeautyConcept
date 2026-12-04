package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Servico;
import br.com.bellagestao.repository.ServicoRepository;

import java.math.BigDecimal;
import java.util.List;

public class ServicoService {

    private final ServicoRepository repositorio = new ServicoRepository();

    public List<Servico> pesquisar(String nome) {
        return repositorio.pesquisar(nome);
    }

    public List<Servico> listarAtivos() {
        return repositorio.listarAtivos();
    }

    public Servico salvar(Servico s) {
        Validador.obrigatorio(s.getNome(), "Nome do serviço");
        Validador.naoNegativo(s.getValor(), "Valor");
        if (s.getDuracaoMinutos() <= 0) {
            throw new NegocioException("A duração deve ser maior que zero.");
        }
        s.setNome(s.getNome().trim());
        return repositorio.salvar(s);
    }

    public void excluir(Servico s) {
        if (s == null || s.isNova()) {
            throw new NegocioException("Selecione um serviço na tabela.");
        }
        if (repositorio.possuiAgendamentos(s.getId())) {
            throw new NegocioException("Este serviço possui agendamentos e não pode ser excluído. Desmarque \"Ativo\" para inativá-lo.");
        }
        repositorio.remover(s.getId());
    }

    public Servico buscarPorId(Long id) {
        return repositorio.buscarPorId(id)
                .orElseThrow(() -> new NegocioException("Serviço não encontrado. Atualize a lista."));
    }

    /** Ativa ou desativa (serviço inativo não aparece para agendar). */
    public Servico alternarAtivo(Servico s) {
        Servico atual = buscarPorId(s.getId());
        atual.setAtivo(!atual.isAtivo());
        return repositorio.salvar(atual);
    }

    /** Alteração rápida do valor. */
    public Servico alterarValor(Servico s, BigDecimal valor) {
        Validador.naoNegativo(valor, "Valor");
        Servico atual = buscarPorId(s.getId());
        atual.setValor(valor);
        return repositorio.salvar(atual);
    }

    public long contarAtivos() {
        return repositorio.contarAtivos();
    }
}
