package br.com.bellagestao.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/**
 * Resultado do relatório de vendas de um período (usado pela tela e pelo PDF).
 */
public record ResumoVendas(LocalDate inicio, LocalDate fim,
                           long quantidadeVendas, BigDecimal faturamento, BigDecimal descontos, long itensVendidos,
                           List<Linha> porPagamento, List<Linha> porDia,
                           List<Linha> maisVendidos, List<Linha> melhoresClientes) {

    /** Uma linha de agrupamento: descrição, quantidade e valor. */
    public record Linha(String descricao, long quantidade, BigDecimal valor) {
    }

    /** Valor médio por venda. */
    public BigDecimal ticketMedio() {
        if (quantidadeVendas == 0) {
            return BigDecimal.ZERO;
        }
        return faturamento.divide(BigDecimal.valueOf(quantidadeVendas), 2, RoundingMode.HALF_UP);
    }

    /** Participação (%) de um valor no faturamento total. */
    public BigDecimal percentual(BigDecimal valor) {
        if (faturamento.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return valor.multiply(BigDecimal.valueOf(100)).divide(faturamento, 1, RoundingMode.HALF_UP);
    }
}
