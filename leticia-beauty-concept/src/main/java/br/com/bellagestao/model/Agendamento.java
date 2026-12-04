package br.com.bellagestao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "agendamento")
public class Agendamento extends EntidadeBase {

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profissional_id", nullable = false)
    private Profissional profissional;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servico_id", nullable = false)
    private Servico servico;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAgendamento status = StatusAgendamento.AGENDADO;

    @Column(length = 255)
    private String observacao;

    public Agendamento() {
    }

    public Agendamento(Cliente cliente, Profissional profissional, Servico servico, LocalDateTime dataHora) {
        this.cliente = cliente;
        this.profissional = profissional;
        this.servico = servico;
        this.dataHora = dataHora;
    }

    // ---------- regras do domínio ----------

    public LocalDateTime getFim() {
        return dataHora.plusMinutes(servico.getDuracaoMinutos());
    }

    /** Dois horários conflitam quando os intervalos [início, fim) se sobrepõem. */
    public boolean conflitaCom(LocalDateTime inicio, LocalDateTime fim) {
        return dataHora.isBefore(fim) && inicio.isBefore(getFim());
    }

    public boolean isAtivo() {
        return status == StatusAgendamento.AGENDADO;
    }

    public void concluir() {
        if (!isAtivo()) {
            throw new NegocioException("Somente agendamentos com status \"Agendado\" podem ser concluídos.");
        }
        status = StatusAgendamento.CONCLUIDO;
    }

    public void cancelar() {
        if (!isAtivo()) {
            throw new NegocioException("Somente agendamentos com status \"Agendado\" podem ser cancelados.");
        }
        status = StatusAgendamento.CANCELADO;
    }

    // ---------- getters e setters ----------

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Profissional getProfissional() {
        return profissional;
    }

    public void setProfissional(Profissional profissional) {
        this.profissional = profissional;
    }

    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        this.servico = servico;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public StatusAgendamento getStatus() {
        return status;
    }

    public void setStatus(StatusAgendamento status) {
        this.status = status;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
