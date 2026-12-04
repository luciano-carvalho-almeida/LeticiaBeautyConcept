package br.com.bellagestao.service;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.model.Servico;
import br.com.bellagestao.repository.AgendamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Horários livres. Usa um repositório FALSO (sem banco): ele devolve
 * a lista de agendamentos que o próprio teste montar.
 */
class AgendamentoServiceTest {

    /** Repositório falso: substitui a consulta ao banco por uma lista em memória. */
    static class RepositorioFalso extends AgendamentoRepository {
        final List<Agendamento> agendamentosDoDia = new ArrayList<>();

        @Override
        public List<Agendamento> listarAtivosDoProfissional(Long profissionalId, LocalDate dia) {
            return agendamentosDoDia;
        }
    }

    private RepositorioFalso repositorio;
    private AgendamentoService service;
    private Profissional profissional;
    private Servico servico60;
    private final LocalDate amanha = LocalDate.now().plusDays(1);

    @BeforeEach
    void preparar() {
        repositorio = new RepositorioFalso();
        service = new AgendamentoService(repositorio);
        profissional = new Profissional("Letícia", "00000000191", "", "", "Esteticista");
        profissional.setId(1L);
        servico60 = new Servico("Hidratação facial", new BigDecimal("120.00"), 60);
    }

    @Test
    void diaVazioTem23HorariosDe08As19() {
        List<LocalTime> livres = service.horariosDisponiveis(profissional, servico60, amanha, null);
        // 08:00, 08:30, ..., 19:00 = 23 horários (o último termina exatamente às 20:00)
        assertEquals(23, livres.size());
        assertEquals(LocalTime.of(8, 0), livres.get(0));
        assertEquals(LocalTime.of(19, 0), livres.get(livres.size() - 1));
    }

    @Test
    void agendamentoDas10As11BloqueiaHorariosSobrepostos() {
        Agendamento existente = new Agendamento(new Cliente(), profissional, servico60, amanha.atTime(10, 0));
        existente.setId(99L);
        repositorio.agendamentosDoDia.add(existente);

        List<LocalTime> livres = service.horariosDisponiveis(profissional, servico60, amanha, null);
        assertFalse(livres.contains(LocalTime.of(9, 30)));
        assertFalse(livres.contains(LocalTime.of(10, 0)));
        assertFalse(livres.contains(LocalTime.of(10, 30)));
        assertTrue(livres.contains(LocalTime.of(9, 0)));
        assertTrue(livres.contains(LocalTime.of(11, 0)));
    }

    @Test
    void dataNoPassadoNaoTemHorarios() {
        List<LocalTime> livres = service.horariosDisponiveis(profissional, servico60,
                LocalDate.now().minusDays(1), null);
        assertTrue(livres.isEmpty());
    }

    @Test
    void servicoDe90MinutosNaoCabeAs1930() {
        Servico servico90 = new Servico("Limpeza de pele", new BigDecimal("150.00"), 90);
        List<LocalTime> livres = service.horariosDisponiveis(profissional, servico90, amanha, null);
        assertFalse(livres.contains(LocalTime.of(19, 30)));
        assertFalse(livres.contains(LocalTime.of(19, 0)));
        assertEquals(LocalTime.of(18, 30), livres.get(livres.size() - 1));
    }

    @Test
    void naEdicaoOProprioAgendamentoNaoBloqueiaOHorario() {
        Agendamento existente = new Agendamento(new Cliente(), profissional, servico60, amanha.atTime(10, 0));
        existente.setId(7L);
        repositorio.agendamentosDoDia.add(existente);

        List<LocalTime> livres = service.horariosDisponiveis(profissional, servico60, amanha, 7L);
        assertTrue(livres.contains(LocalTime.of(10, 0)));
    }
}
