package br.com.bellagestao.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regra de conflito de horário: A = 10:00 com serviço de 60 min (termina 11:00).
 */
class AgendamentoTest {

    private static final LocalDateTime DIA = LocalDateTime.of(2030, 1, 15, 0, 0);
    private Agendamento a;

    @BeforeEach
    void preparar() {
        Servico servico = new Servico("Limpeza de pele", new BigDecimal("150.00"), 60);
        a = new Agendamento(new Cliente(), new Profissional(), servico, DIA.withHour(10));
    }

    private boolean conflita(int hora, int minuto, int duracao) {
        LocalDateTime inicio = DIA.withHour(hora).withMinute(minuto);
        return a.conflitaCom(inicio, inicio.plusMinutes(duracao));
    }

    @Test
    void sobrepoeNoMeio() {
        assertTrue(conflita(10, 30, 60));
    }

    @Test
    void encostaNoFimNaoConflita() {
        assertFalse(conflita(11, 0, 60));
    }

    @Test
    void sobrepoeOInicio() {
        assertTrue(conflita(9, 30, 45));
    }

    @Test
    void mesmoHorarioDeInicioConflita() {
        assertTrue(conflita(10, 0, 30));
    }

    @Test
    void terminaAntesNaoConflita() {
        assertFalse(conflita(9, 0, 60));
    }

    @Test
    void fimCalculadoPelaDuracaoDoServico() {
        assertEquals(DIA.withHour(11), a.getFim());
    }

    @Test
    void naoConcluiAgendamentoCancelado() {
        a.cancelar();
        assertThrows(NegocioException.class, a::concluir);
    }

    @Test
    void naoCancelaAgendamentoConcluido() {
        a.concluir();
        assertThrows(NegocioException.class, a::cancelar);
    }
}
