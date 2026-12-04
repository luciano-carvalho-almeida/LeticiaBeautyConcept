package br.com.bellagestao.controller;

import br.com.bellagestao.service.RelatorioService;
import br.com.bellagestao.service.ResumoVendas;
import br.com.bellagestao.service.VendaService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Relatório de vendas do período: indicadores, gráfico por dia, formas de pagamento,
 * produtos mais vendidos e melhores clientes (tudo a partir de consultas JPQL).
 */
public class RelatorioVendasController {

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFim;

    @FXML private Label lblFaturamento;
    @FXML private Label lblQuantidade;
    @FXML private Label lblTicket;
    @FXML private Label lblItens;
    @FXML private Label lblDescontos;
    @FXML private Label lblTituloGrafico;
    @FXML private Label lblRodape;

    @FXML private BarChart<String, Number> graficoDias;

    @FXML private TableView<ResumoVendas.Linha> tabPagamento;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabPagamentoDesc;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabPagamentoQtd;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabPagamentoValor;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabPagamentoPerc;

    @FXML private TableView<ResumoVendas.Linha> tabProdutos;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabProdutosDesc;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabProdutosQtd;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabProdutosValor;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabProdutosPerc;

    @FXML private TableView<ResumoVendas.Linha> tabClientes;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabClientesDesc;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabClientesQtd;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabClientesValor;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabClientesPerc;

    @FXML private TableView<ResumoVendas.Linha> tabDias;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabDiasDesc;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabDiasQtd;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabDiasValor;
    @FXML private TableColumn<ResumoVendas.Linha, String> tabDiasPerc;

    private final VendaService vendaService = new VendaService();
    private final RelatorioService relatorioService = new RelatorioService();
    private ResumoVendas resumo;

    private static final int MAX_DIAS_COMPLETOS = 62;
    private static final double LARGURA_MAX_BARRA = 40;

    @FXML
    private void initialize() {
        configurar(tabPagamento, tabPagamentoDesc, tabPagamentoQtd, tabPagamentoValor, tabPagamentoPerc);
        configurar(tabProdutos, tabProdutosDesc, tabProdutosQtd, tabProdutosValor, tabProdutosPerc);
        configurar(tabClientes, tabClientesDesc, tabClientesQtd, tabClientesValor, tabClientesPerc);
        configurar(tabDias, tabDiasDesc, tabDiasQtd, tabDiasValor, tabDiasPerc);
        graficoDias.setBarGap(0);
        graficoDias.widthProperty().addListener((o, antes, agora) -> ajustarLarguraBarras());
        esteMes();
    }

    /** As 4 tabelas têm as mesmas colunas: descrição, quantidade, valor e % do faturamento. */
    private void configurar(TableView<ResumoVendas.Linha> tabela, TableColumn<ResumoVendas.Linha, String> desc,
                            TableColumn<ResumoVendas.Linha, String> qtd, TableColumn<ResumoVendas.Linha, String> valor,
                            TableColumn<ResumoVendas.Linha, String> perc) {
        Tabelas.coluna(desc, ResumoVendas.Linha::descricao);
        Tabelas.coluna(qtd, ResumoVendas.Linha::quantidade);
        Tabelas.coluna(valor, l -> Formatador.moeda(l.valor()));
        Tabelas.coluna(perc, l -> resumo == null ? "" : resumo.percentual(l.valor()) + "%");
        tabela.setPlaceholder(new Label("Sem vendas no período."));
    }

    @FXML
    private void gerar() {
        try {
            resumo = vendaService.resumo(dpInicio.getValue(), dpFim.getValue());
            lblFaturamento.setText(Formatador.moeda(resumo.faturamento()));
            lblQuantidade.setText(String.valueOf(resumo.quantidadeVendas()));
            lblTicket.setText(Formatador.moeda(resumo.ticketMedio()));
            lblItens.setText(String.valueOf(resumo.itensVendidos()));
            lblDescontos.setText(Formatador.moeda(resumo.descontos()));

            Tabelas.atualizar(tabPagamento, resumo.porPagamento());
            Tabelas.atualizar(tabProdutos, resumo.maisVendidos());
            Tabelas.atualizar(tabClientes, resumo.melhoresClientes());
            Tabelas.atualizar(tabDias, resumo.porDia());

            montarGrafico();
            lblTituloGrafico.setText("Faturamento por dia (" + Formatador.data(resumo.inicio())
                    + " a " + Formatador.data(resumo.fim()) + ")");
            lblRodape.setText("Gerado em " + Formatador.dataHora(LocalDateTime.now())
                    + " • % = participação no faturamento do período • vendas de balcão não entram em \"Melhores clientes\"");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    /**
     * Uma barra por dia. Em períodos de até 2 meses mostra também os dias sem venda (valor zero),
     * para o gráfico ficar proporcional; em períodos maiores, só os dias com venda.
     */
    private void montarGrafico() {
        Map<String, BigDecimal> valores = new LinkedHashMap<>();
        for (ResumoVendas.Linha dia : resumo.porDia()) {
            valores.put(dia.descricao(), dia.valor());
        }
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        if (ChronoUnit.DAYS.between(resumo.inicio(), resumo.fim()) <= MAX_DIAS_COMPLETOS) {
            for (LocalDate d = resumo.inicio(); !d.isAfter(resumo.fim()); d = d.plusDays(1)) {
                String chave = Formatador.data(d);
                serie.getData().add(new XYChart.Data<>(chave.substring(0, 5), valores.getOrDefault(chave, BigDecimal.ZERO)));
            }
        } else {
            valores.forEach((dia, valor) -> serie.getData().add(new XYChart.Data<>(dia.substring(0, 5), valor)));
        }
        graficoDias.getData().setAll(serie);
        ajustarLarguraBarras();
    }

    /** Limita a largura de cada barra: com poucos dias o JavaFX esticaria a barra por toda a largura. */
    private void ajustarLarguraBarras() {
        int barras = graficoDias.getData().isEmpty() ? 0 : graficoDias.getData().get(0).getData().size();
        if (barras == 0 || graficoDias.getWidth() <= 0) {
            return;
        }
        double larguraCategoria = (graficoDias.getWidth() - 80) / barras; // 80 px ~ eixo Y e margens
        graficoDias.setCategoryGap(Math.max(2, larguraCategoria - LARGURA_MAX_BARRA));
    }

    @FXML
    private void hoje() {
        periodo(LocalDate.now(), LocalDate.now());
    }

    @FXML
    private void esteMes() {
        periodo(LocalDate.now().withDayOfMonth(1), LocalDate.now());
    }

    @FXML
    private void mesPassado() {
        LocalDate inicio = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        periodo(inicio, inicio.withDayOfMonth(inicio.lengthOfMonth()));
    }

    @FXML
    private void ultimos30Dias() {
        periodo(LocalDate.now().minusDays(29), LocalDate.now());
    }

    private void periodo(LocalDate inicio, LocalDate fim) {
        dpInicio.setValue(inicio);
        dpFim.setValue(fim);
        gerar();
    }

    @FXML
    private void exportarPdf() {
        try {
            Path pdf = relatorioService.gerarVendas(dpInicio.getValue(), dpFim.getValue());
            Alertas.sucesso("Relatório gerado em:\n" + pdf.toAbsolutePath());
            Arquivos.abrir(pdf);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
