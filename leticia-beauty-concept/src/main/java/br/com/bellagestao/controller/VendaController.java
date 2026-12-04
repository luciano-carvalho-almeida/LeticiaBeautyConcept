package br.com.bellagestao.controller;

import br.com.bellagestao.model.ItemVenda;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.service.VendaService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Vendas no padrão "lista + ações": histórico no centro, "+ Nova venda" abre o carrinho. */
public class VendaController {

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFim;
    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnVerItens;

    @FXML private TableView<Venda> tabela;
    @FXML private TableColumn<Venda, String> colVendaNumero;
    @FXML private TableColumn<Venda, String> colVendaData;
    @FXML private TableColumn<Venda, String> colVendaCliente;
    @FXML private TableColumn<Venda, String> colVendaPagamento;
    @FXML private TableColumn<Venda, String> colVendaItens;
    @FXML private TableColumn<Venda, String> colVendaDesconto;
    @FXML private TableColumn<Venda, String> colVendaTotal;

    private final VendaService service = new VendaService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colVendaNumero, Venda::getId);
        Tabelas.coluna(colVendaData, v -> Formatador.dataHora(v.getDataHora()));
        Tabelas.coluna(colVendaCliente, v -> v.getCliente() == null ? "Balcão" : v.getCliente().getNome());
        Tabelas.coluna(colVendaPagamento, Venda::getFormaPagamento);
        Tabelas.coluna(colVendaItens, Venda::getQuantidadeItens);
        Tabelas.coluna(colVendaDesconto, v -> Formatador.moeda(v.getDesconto()));
        Tabelas.coluna(colVendaTotal, v -> Formatador.moeda(v.getTotal()));
        tabela.setPlaceholder(new Label("Nenhuma venda no período. Clique em \"+ Nova venda\"."));

        Tabelas.habilitarComSelecao(tabela, btnVerItens);
        Tabelas.atalhos(tabela, this::verItens, null);
        Tabelas.linhas(tabela, null, this::verItens, new ContextMenu(Tabelas.item("Ver itens", this::verItens)));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, v) ->
                lblSelecionado.setText(v == null ? "Selecione uma venda"
                        : "Venda nº " + v.getId() + "  •  " + Formatador.moeda(v.getTotal())));

        dpInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dpFim.setValue(LocalDate.now());
        dpInicio.valueProperty().addListener((o, a, n) -> filtrar());
        dpFim.valueProperty().addListener((o, a, n) -> filtrar());
        filtrar();
    }

    @FXML
    private void filtrar() {
        try {
            if (dpInicio.getValue() == null || dpFim.getValue() == null || dpFim.getValue().isBefore(dpInicio.getValue())) {
                return;
            }
            List<Venda> lista = service.listarPorPeriodo(dpInicio.getValue(), dpFim.getValue());
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            BigDecimal total = lista.stream().map(Venda::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotal.setText(lista.size() + " venda(s)  •  " + Formatador.moeda(total));
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void verHoje() {
        dpInicio.setValue(LocalDate.now());
        dpFim.setValue(LocalDate.now());
    }

    @FXML
    private void verMes() {
        dpInicio.setValue(LocalDate.now().withDayOfMonth(1));
        dpFim.setValue(LocalDate.now());
    }

    @FXML
    private void novaVenda() {
        VendaFormController form = Janelas.abrirModal("venda-form.fxml", "Nova venda",
                tabela.getScene().getWindow(), null);
        if (form != null && form.isConfirmado()) {
            filtrar();
        }
    }

    /** Abre o relatório de vendas completo numa janela. */
    @FXML
    private void abrirRelatorio() {
        Janelas.abrirModal("relatorio-vendas.fxml", "Relatório de vendas", tabela.getScene().getWindow());
    }

    @FXML
    private void verItens() {
        Venda v = tabela.getSelectionModel().getSelectedItem();
        if (v == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Data: ").append(Formatador.dataHora(v.getDataHora())).append('\n')
                .append("Cliente: ").append(v.getCliente() == null ? "Balcão" : v.getCliente().getNome()).append('\n')
                .append("Pagamento: ").append(v.getFormaPagamento()).append("\n\n");
        for (ItemVenda i : v.getItens()) {
            sb.append(i.getQuantidade()).append(" x ").append(i.getProduto().getNome())
                    .append(" @ ").append(Formatador.moeda(i.getPrecoUnitario()))
                    .append(" = ").append(Formatador.moeda(i.getSubtotal())).append('\n');
        }
        sb.append("\nSubtotal: ").append(Formatador.moeda(v.getSubtotal()))
                .append("\nDesconto: ").append(Formatador.moeda(v.getDesconto()))
                .append("\nTotal: ").append(Formatador.moeda(v.getTotal()));
        Alertas.texto("Venda nº " + v.getId(), sb.toString());
    }
}
