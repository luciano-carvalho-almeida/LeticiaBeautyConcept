package br.com.bellagestao.controller;

import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.FormaPagamento;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.service.ClienteService;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.VendaService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.math.BigDecimal;

/**
 * Venda de UM produto direto da tela de Produtos (usa a mesma regra da tela Vendas:
 * valida estoque e baixa o estoque na mesma transação).
 */
public class VendaRapidaController extends DialogoBase {

    @FXML private Label lblProduto;
    @FXML private Label lblPrecoEstoque;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtDesconto;
    @FXML private ComboBox<FormaPagamento> cbFormaPagamento;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private Label lblTotal;
    @FXML private Label lblErro;

    private final VendaService vendaService = new VendaService();
    private final ClienteService clienteService = new ClienteService();
    private Produto produto;

    @FXML
    private void initialize() {
        cbFormaPagamento.setItems(FXCollections.observableArrayList(FormaPagamento.values()));
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteService.listar()));
        } catch (Exception e) {
            Alertas.erro(e);
        }
        txtQuantidade.textProperty().addListener((o, a, n) -> atualizarTotal());
        txtDesconto.textProperty().addListener((o, a, n) -> atualizarTotal());
    }

    public void setProduto(Produto p) {
        this.produto = p;
        lblProduto.setText(p.getNome());
        lblPrecoEstoque.setText("Preço: " + Formatador.moeda(p.getPrecoVenda()) + "   •   Em estoque: " + p.getQuantidadeEstoque());
        atualizarTotal();
    }

    /** Monta uma venda de teste (sem gravar) só para mostrar o total e os erros na hora. */
    private Venda montarVenda() {
        Venda v = new Venda();
        v.adicionarItem(produto, Conversor.paraInteiro(txtQuantidade.getText(), "Quantidade"));
        v.aplicarDesconto(Conversor.paraDecimal(txtDesconto.getText(), "Desconto"));
        return v;
    }

    private void atualizarTotal() {
        if (produto == null) {
            return;
        }
        try {
            lblTotal.setText(Formatador.moeda(montarVenda().getTotal()));
            lblErro.setText(" ");
        } catch (Exception e) {
            lblTotal.setText(Formatador.moeda(BigDecimal.ZERO));
            lblErro.setText(e.getMessage());
        }
    }

    @FXML
    private void confirmar() {
        try {
            Venda venda = new Venda();
            venda.adicionarItem(produto, Conversor.paraInteiro(txtQuantidade.getText(), "Quantidade"));
            Venda registrada = vendaService.finalizar(venda, cbCliente.getValue(), cbFormaPagamento.getValue(),
                    Conversor.paraDecimal(txtDesconto.getText(), "Desconto"));
            Alertas.sucesso("Venda nº " + registrada.getId() + " registrada. Total: "
                    + Formatador.moeda(registrada.getTotal()) + ".\nO estoque foi atualizado.");
            confirmarEFechar(txtQuantidade);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        fechar(txtQuantidade);
    }
}
