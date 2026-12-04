package br.com.bellagestao.controller;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.util.Formatador;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.DashboardService;
import br.com.bellagestao.service.RelatorioService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.nio.file.Path;
import java.time.LocalTime;

public class DashboardController {

    @FXML private Label lblSaudacao;
    @FXML private Label lblClientes;
    @FXML private Label lblProdutos;
    @FXML private Label lblEstoqueBaixo;
    @FXML private Label lblServicos;
    @FXML private Label lblAgendamentos;
    @FXML private Label lblVendasMes;

    @FXML private TableView<Agendamento> tabelaAgenda;
    @FXML private TableColumn<Agendamento, String> colAgData;
    @FXML private TableColumn<Agendamento, String> colAgCliente;
    @FXML private TableColumn<Agendamento, String> colAgServico;
    @FXML private TableColumn<Agendamento, String> colAgProfissional;

    @FXML private TableView<Produto> tabelaEstoque;
    @FXML private TableColumn<Produto, String> colEstProduto;
    @FXML private TableColumn<Produto, String> colEstCategoria;
    @FXML private TableColumn<Produto, String> colEstQuantidade;
    @FXML private TableColumn<Produto, String> colEstMinimo;

    private final DashboardService service = new DashboardService();
    private final RelatorioService relatorioService = new RelatorioService();

    @FXML
    private void initialize() {
        int hora = LocalTime.now().getHour();
        lblSaudacao.setText((hora < 12 ? "Bom dia" : hora < 18 ? "Boa tarde" : "Boa noite")
                + ", Letícia!");

        Tabelas.coluna(colAgData, a -> Formatador.dataHora(a.getDataHora()));
        Tabelas.coluna(colAgCliente, a -> a.getCliente().getNome());
        Tabelas.coluna(colAgServico, a -> a.getServico().getNome());
        Tabelas.coluna(colAgProfissional, a -> a.getProfissional().getNome());
        tabelaAgenda.setPlaceholder(new Label("Nenhum agendamento futuro."));

        Tabelas.coluna(colEstProduto, Produto::getNome);
        Tabelas.coluna(colEstCategoria, Produto::getCategoria);
        Tabelas.coluna(colEstQuantidade, Produto::getQuantidadeEstoque);
        Tabelas.coluna(colEstMinimo, Produto::getEstoqueMinimo);
        tabelaEstoque.setPlaceholder(new Label("Nenhum produto abaixo do estoque mínimo."));
        atualizar();
    }

    /** Gera o PDF com produtos a vencer, vencidos e com estoque baixo. */
    @FXML
    private void gerarRelatorioProdutos() {
        try {
            Path pdf = relatorioService.gerarProdutosAlerta();
            Alertas.sucesso("Relatório gerado em:\n" + pdf.toAbsolutePath());
            Arquivos.abrir(pdf);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void atualizar() {
        try {
            DashboardService.Resumo r = service.carregar();
            lblClientes.setText(String.valueOf(r.clientes()));
            lblProdutos.setText(String.valueOf(r.produtos()));
            lblEstoqueBaixo.setText(String.valueOf(r.estoqueBaixo()));
            lblServicos.setText(String.valueOf(r.servicosAtivos()));
            lblAgendamentos.setText(String.valueOf(r.agendamentosFuturos()));
            lblVendasMes.setText(Formatador.moeda(r.faturamentoMes()) + " (" + r.vendasMes() + ")");
            Tabelas.atualizar(tabelaAgenda, r.proximosAgendamentos());
            Tabelas.atualizar(tabelaEstoque, r.produtosEstoqueBaixo());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
