package br.com.bellagestao.controller;

import br.com.bellagestao.model.FormaPagamento;
import br.com.bellagestao.model.ItemVenda;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ProdutoService;
import br.com.bellagestao.service.VendaService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;

/** Carrinho da venda (janela modal): vários produtos, desconto e pagamento. */
public class VendaFormController extends DialogoBase {

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<FormaPagamento> cbFormaPagamento;
    @FXML private ComboBox<Produto> cbProduto;
    @FXML private TextField txtQuantidade;
    @FXML private Label lblPrecoProduto;

    @FXML private TableView<ItemVenda> tabelaItens;
    @FXML private TableColumn<ItemVenda, String> colItemProduto;
    @FXML private TableColumn<ItemVenda, String> colItemQuantidade;
    @FXML private TableColumn<ItemVenda, String> colItemPreco;
    @FXML private TableColumn<ItemVenda, String> colItemSubtotal;
    @FXML private Button btnRemover;

    @FXML private TextField txtDesconto;
    @FXML private Label lblSubtotal;
    @FXML private Label lblTotalVenda;
    @FXML private Label lblErroDesconto;

    private final VendaService vendaService = new VendaService();
    private final ProdutoService produtoService = new ProdutoService();
    private final ClienteService clienteService = new ClienteService();
    private final Venda venda = new Venda();

    @FXML
    private void initialize() {
        Tabelas.coluna(colItemProduto, i -> i.getProduto().getNome());
        Tabelas.coluna(colItemQuantidade, ItemVenda::getQuantidade);
        Tabelas.coluna(colItemPreco, i -> Formatador.moeda(i.getPrecoUnitario()));
        Tabelas.coluna(colItemSubtotal, i -> Formatador.moeda(i.getSubtotal()));
        tabelaItens.setPlaceholder(new Label("Escolha um produto e clique em Adicionar."));
        Tabelas.habilitarComSelecao(tabelaItens, btnRemover);
        Tabelas.atalhos(tabelaItens, null, this::removerItem);

        cbFormaPagamento.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteService.listar()));
            cbProduto.setItems(FXCollections.observableArrayList(produtoService.listarComEstoque()));
        } catch (Exception e) {
            Alertas.erro(e);
        }
        cbProduto.valueProperty().addListener((o, a, p) -> lblPrecoProduto.setText(p == null ? " "
                : "Preço: " + Formatador.moeda(p.getPrecoVenda()) + "   •   Em estoque: " + p.getQuantidadeEstoque()));
        txtDesconto.textProperty().addListener((o, a, n) -> atualizarTotais());
        atualizarTotais();
    }

    @FXML
    private void adicionarItem() {
        try {
            venda.adicionarItem(cbProduto.getValue(), Conversor.paraInteiro(txtQuantidade.getText(), "Quantidade"));
            Tabelas.atualizar(tabelaItens, venda.getItens());
            cbProduto.setValue(null);
            txtQuantidade.setText("1");
            atualizarTotais();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void removerItem() {
        ItemVenda item = tabelaItens.getSelectionModel().getSelectedItem();
        if (item != null) {
            venda.removerItem(item);
            Tabelas.atualizar(tabelaItens, venda.getItens());
            atualizarTotais();
        }
    }

    /** Mostra subtotal e total sem alterar a venda (o desconto é aplicado ao finalizar). */
    private void atualizarTotais() {
        BigDecimal subtotal = venda.getSubtotal();
        lblSubtotal.setText(Formatador.moeda(subtotal));
        lblErroDesconto.setText(" ");
        BigDecimal desconto = BigDecimal.ZERO;
        try {
            desconto = Conversor.paraDecimal(txtDesconto.getText(), "Desconto");
            if (desconto.signum() < 0) {
                lblErroDesconto.setText("O desconto não pode ser negativo.");
                desconto = BigDecimal.ZERO;
            } else if (desconto.compareTo(subtotal) > 0) {
                lblErroDesconto.setText("O desconto não pode ser maior que o subtotal.");
                desconto = BigDecimal.ZERO;
            }
        } catch (Exception e) {
            lblErroDesconto.setText("Desconto inválido.");
        }
        lblTotalVenda.setText(Formatador.moeda(subtotal.subtract(desconto)));
    }

    @FXML
    private void finalizarVenda() {
        try {
            Venda registrada = vendaService.finalizar(venda, cbCliente.getValue(), cbFormaPagamento.getValue(),
                    Conversor.paraDecimal(txtDesconto.getText(), "Desconto"));
            Alertas.sucesso("Venda nº " + registrada.getId() + " registrada.\nTotal: "
                    + Formatador.moeda(registrada.getTotal()) + "\nO estoque foi atualizado.");
            confirmarEFechar(cbProduto);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        if (venda.getItens().isEmpty() || Alertas.confirmar("Descartar os itens desta venda?")) {
            fechar(cbProduto);
        }
    }
}
