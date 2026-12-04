package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.model.Servico;
import br.com.bellagestao.model.StatusAgendamento;
import br.com.bellagestao.repository.AgendamentoRepository;
import br.com.bellagestao.util.Formatador;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AgendamentoService {

    public static final LocalTime ABERTURA = LocalTime.of(8, 0);
    public static final LocalTime FECHAMENTO = LocalTime.of(20, 0);
    public static final int INTERVALO_MINUTOS = 30;

    private final AgendamentoRepository repositorio;

    public AgendamentoService() {
        this(new AgendamentoRepository());
    }

    /** Permite usar outro repositório (ex.: um repositório falso nos testes). */
    public AgendamentoService(AgendamentoRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Agendamento> listar(LocalDate inicio, LocalDate fim, StatusAgendamento status) {
        if (inicio == null || fim == null) {
            throw new NegocioException("Informe o período.");
        }
        if (fim.isBefore(inicio)) {
            throw new NegocioException("A data final deve ser igual ou posterior à inicial.");
        }
        return repositorio.listar(inicio, fim, status);
    }

    public Agendamento salvar(Agendamento a) {
        Validador.obrigatorio(a.getCliente(), "Cliente");
        Validador.obrigatorio(a.getServico(), "Serviço");
        Validador.obrigatorio(a.getProfissional(), "Profissional");
        Validador.obrigatorio(a.getDataHora(), "Data e horário");

        if (!a.isAtivo()) {
            throw new NegocioException("Agendamentos concluídos ou cancelados não podem ser alterados.");
        }
        if (a.isNova() && a.getDataHora().isBefore(LocalDateTime.now())) {
            throw new NegocioException("Não é possível agendar em data/horário que já passou.");
        }
        if (!a.getServico().isAtivo()) {
            throw new NegocioException("O serviço selecionado está inativo.");
        }
        LocalTime inicio = a.getDataHora().toLocalTime();
        if (inicio.isBefore(ABERTURA) || a.getFim().toLocalTime().isAfter(FECHAMENTO)
                || !a.getFim().toLocalDate().equals(a.getDataHora().toLocalDate())) {
            throw new NegocioException("O atendimento deve ocorrer entre " + ABERTURA + " e " + FECHAMENTO + ".");
        }
        verificarConflito(a);
        return repositorio.salvar(a);
    }

    /** Regra: o mesmo profissional não pode ter dois atendimentos sobrepostos. */
    private void verificarConflito(Agendamento novo) {
        List<Agendamento> doDia = repositorio.listarAtivosDoProfissional(
                novo.getProfissional().getId(), novo.getDataHora().toLocalDate());
        for (Agendamento existente : doDia) {
            if (existente.getId() != null && existente.getId().equals(novo.getId())) {
                continue;
            }
            if (existente.conflitaCom(novo.getDataHora(), novo.getFim())) {
                throw new NegocioException("Horário indisponível: " + novo.getProfissional().getNome()
                        + " já atende \"" + existente.getServico().getNome() + "\" das "
                        + Formatador.HORA.format(existente.getDataHora()) + " às "
                        + Formatador.HORA.format(existente.getFim()) + ".");
            }
        }
    }

    /** Horários livres do profissional para o serviço escolhido no dia. */
    public List<LocalTime> horariosDisponiveis(Profissional profissional, Servico servico,
                                               LocalDate dia, Long ignorarId) {
        List<LocalTime> livres = new ArrayList<>();
        if (profissional == null || servico == null || dia == null) {
            return livres;
        }
        List<Agendamento> doDia = repositorio.listarAtivosDoProfissional(profissional.getId(), dia);
        LocalDateTime agora = LocalDateTime.now();
        int inicioMin = ABERTURA.toSecondOfDay() / 60;
        int fimMin = FECHAMENTO.toSecondOfDay() / 60;
        for (int m = inicioMin; m + servico.getDuracaoMinutos() <= fimMin; m += INTERVALO_MINUTOS) {
            LocalTime t = LocalTime.ofSecondOfDay(m * 60L);
            LocalDateTime ini = dia.atTime(t);
            LocalDateTime fim = ini.plusMinutes(servico.getDuracaoMinutos());
            if (ini.isBefore(agora)) {
                continue;
            }
            boolean ocupado = doDia.stream()
                    .filter(a -> ignorarId == null || !ignorarId.equals(a.getId()))
                    .anyMatch(a -> a.conflitaCom(ini, fim));
            if (!ocupado) {
                livres.add(t);
            }
        }
        return livres;
    }

    public Agendamento concluir(Agendamento a) {
        exigirSelecao(a);
        a.concluir();
        return repositorio.salvar(a);
    }

    public Agendamento cancelar(Agendamento a) {
        exigirSelecao(a);
        a.cancelar();
        return repositorio.salvar(a);
    }

    public List<Agendamento> listarProximos(int limite) {
        return repositorio.listarProximos(limite);
    }

    public long contarFuturos() {
        return repositorio.contarAtivosAPartirDeHoje();
    }

    private static void exigirSelecao(Agendamento a) {
        if (a == null || a.isNova()) {
            throw new NegocioException("Selecione um agendamento na tabela.");
        }
    }
}
