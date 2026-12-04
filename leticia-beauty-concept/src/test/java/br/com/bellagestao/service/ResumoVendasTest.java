package br.com.bellagestao.service;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.FormaPagamento;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.model.Venda;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Cálculos do relatório de vendas (sem banco). */
class ResumoVendasTest {

    private ResumoVendas resumo(long vendas, String faturamento) {
        LocalDate hoje = LocalDate.now();
        return new ResumoVendas(hoje, hoje, vendas, new BigDecimal(faturamento), BigDecimal.ZERO, 0,
                List.of(), List.of(), List.of(), List.of());
    }

    @Test
    void ticketMedioEhFaturamentoDivididoPelasVendas() {
        assertEquals(new BigDecimal("33.33"), resumo(3, "100.00").ticketMedio());
    }

    @Test
    void ticketMedioSemVendasEhZero() {
        assertEquals(0, BigDecimal.ZERO.compareTo(resumo(0, "0").ticketMedio()));
    }

    @Test
    void percentualDoFaturamento() {
        assertEquals(new BigDecimal("25.0"), resumo(4, "200.00").percentual(new BigDecimal("50.00")));
    }

    @Test
    void agrupaVendasPorDiaEmOrdemCronologica() {
        Produto creme = new Produto("Creme", new Categoria("Cremes"), new BigDecimal("10.00"), 100);
        creme.setId(1L);
        Venda v1 = venda(creme, 2, LocalDateTime.of(2030, 1, 2, 10, 0)); // 20,00
        Venda v2 = venda(creme, 1, LocalDateTime.of(2030, 1, 1, 9, 0));  // 10,00
        Venda v3 = venda(creme, 3, LocalDateTime.of(2030, 1, 2, 15, 0)); // 30,00

        List<ResumoVendas.Linha> dias = VendaService.agruparPorDia(List.of(v1, v2, v3));

        assertEquals(2, dias.size());
        assertEquals("01/01/2030", dias.get(0).descricao());
        assertEquals(1, dias.get(0).quantidade());
        assertEquals("02/01/2030", dias.get(1).descricao());
        assertEquals(2, dias.get(1).quantidade());
        assertEquals(0, new BigDecimal("50.00").compareTo(dias.get(1).valor()));
    }

    private Venda venda(Produto p, int qtd, LocalDateTime quando) {
        Venda v = new Venda();
        v.adicionarItem(p, qtd);
        v.setFormaPagamento(FormaPagamento.PIX);
        v.setDataHora(quando);
        return v;
    }
}
