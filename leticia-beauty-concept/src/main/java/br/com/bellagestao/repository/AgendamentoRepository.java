package br.com.bellagestao.repository;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.StatusAgendamento;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AgendamentoRepository extends RepositorioJpa<Agendamento> {

    public AgendamentoRepository() {
        super(Agendamento.class);
    }

    /** Agenda entre duas datas (inclusive), com filtro opcional de status. */
    public List<Agendamento> listar(LocalDate inicio, LocalDate fim, StatusAgendamento status) {
        String jpql = "select a from Agendamento a where a.dataHora >= :ini and a.dataHora < :fim"
                + (status != null ? " and a.status = :status" : "")
                + " order by a.dataHora";
        return consultar(em -> {
            TypedQuery<Agendamento> q = em.createQuery(jpql, Agendamento.class)
                    .setParameter("ini", inicio.atStartOfDay())
                    .setParameter("fim", fim.plusDays(1).atStartOfDay());
            if (status != null) {
                q.setParameter("status", status);
            }
            return q.getResultList();
        });
    }

    /** Agendamentos ativos de um profissional no dia (para checar conflitos). */
    public List<Agendamento> listarAtivosDoProfissional(Long profissionalId, LocalDate dia) {
        return consultar(em -> em.createQuery(
                        "select a from Agendamento a where a.profissional.id = :prof and a.status = :status "
                                + "and a.dataHora >= :ini and a.dataHora < :fim", Agendamento.class)
                .setParameter("prof", profissionalId)
                .setParameter("status", StatusAgendamento.AGENDADO)
                .setParameter("ini", dia.atStartOfDay())
                .setParameter("fim", dia.plusDays(1).atStartOfDay())
                .getResultList());
    }

    public List<Agendamento> listarPorCliente(Long clienteId) {
        return consultar(em -> em.createQuery(
                        "select a from Agendamento a where a.cliente.id = :id order by a.dataHora desc",
                        Agendamento.class)
                .setParameter("id", clienteId).getResultList());
    }

    public List<Agendamento> listarProximos(int limite) {
        return consultar(em -> em.createQuery(
                        "select a from Agendamento a where a.status = :status and a.dataHora >= :agora "
                                + "order by a.dataHora", Agendamento.class)
                .setParameter("status", StatusAgendamento.AGENDADO)
                .setParameter("agora", LocalDateTime.now())
                .setMaxResults(limite)
                .getResultList());
    }

    public long contarAtivosAPartirDeHoje() {
        return consultar(em -> em.createQuery(
                        "select count(a) from Agendamento a where a.status = :status and a.dataHora >= :hoje",
                        Long.class)
                .setParameter("status", StatusAgendamento.AGENDADO)
                .setParameter("hoje", LocalDate.now().atStartOfDay())
                .getSingleResult());
    }
}
