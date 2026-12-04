package br.com.bellagestao.controller;

import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ProdutoService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;

/** Entrada ou saída rápida de estoque, com prévia do estoque resultante. */
public class AjusteEstoqueController extends DialogoBase {

    @FXML private Label lblProduto;
    @FXML private Label lblEstoqueAtual;
    @FXML private RadioButton rbEntrada;
    @FXML private RadioButton rbSaida;
    @FXML private TextField txtQuantidade;
    @FXML private Label lblPrevisao;

    private final ProdutoService service = new ProdutoService();
    private Produto produto;

    @FXML
    private void initialize() {
        txtQuantidade.textProperty().addListener((o, a, n) -> atualizarPrevisao());
        rbEntrada.selectedProperty().addListener((o, a, n) -> atualizarPrevisao());
    }

    public void setProduto(Produto p) {
        this.produto = p;
        lblProduto.setText(p.getNome());
        lblEstoqueAtual.setText("Estoque atual: " + p.getQuantidadeEstoque() + "  (mínimo " + p.getEstoqueMinimo() + ")");
        txtQuantidade.requestFocus();
    }

    private void atualizarPrevisao() {
        try {
            int qtd = Conversor.paraInteiro(txtQuantidade.getText(), "Quantidade");
            int novo = rbEntrada.isSelected() ? produto.getQuantidadeEstoque() + qtd : produto.getQuantidadeEstoque() - qtd;
            lblPrevisao.setText(qtd <= 0 ? " " : novo < 0 ? "Quantidade maior que o estoque!" : "Novo estoque: " + novo);
        } catch (Exception e) {
            lblPrevisao.setText("Digite um número inteiro.");
        }
    }

    @FXML
    private void confirmar() {
        try {
            int qtd = Conversor.paraInteiro(txtQuantidade.getText(), "Quantidade");
            Produto atualizado = service.ajustarEstoque(produto, qtd, rbEntrada.isSelected());
            Alertas.sucesso("Estoque de \"" + atualizado.getNome() + "\" atualizado para " + atualizado.getQuantidadeEstoque() + ".");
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
