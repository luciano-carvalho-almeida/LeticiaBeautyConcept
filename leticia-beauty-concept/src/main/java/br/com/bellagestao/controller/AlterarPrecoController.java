package br.com.bellagestao.controller;

import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ProdutoService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Alteração rápida dos preços, mostrando a margem de lucro. */
public class AlterarPrecoController extends DialogoBase {

    @FXML private Label lblProduto;
    @FXML private TextField txtPrecoCusto;
    @FXML private TextField txtPrecoVenda;
    @FXML private Label lblMargem;

    private final ProdutoService service = new ProdutoService();
    private Produto produto;

    @FXML
    private void initialize() {
        txtPrecoCusto.textProperty().addListener((o, a, n) -> atualizarMargem());
        txtPrecoVenda.textProperty().addListener((o, a, n) -> atualizarMargem());
    }

    public void setProduto(Produto p) {
        this.produto = p;
        lblProduto.setText(p.getNome());
        txtPrecoCusto.setText(Formatador.decimal(p.getPrecoCusto()));
        txtPrecoVenda.setText(Formatador.decimal(p.getPrecoVenda()));
    }

    /** Margem = (venda - custo) / venda. */
    private void atualizarMargem() {
        try {
            BigDecimal custo = Conversor.paraDecimal(txtPrecoCusto.getText(), "Preço de custo");
            BigDecimal venda = Conversor.paraDecimal(txtPrecoVenda.getText(), "Preço de venda");
            if (venda.signum() <= 0) {
                lblMargem.setText(" ");
                return;
            }
            BigDecimal margem = venda.subtract(custo).multiply(BigDecimal.valueOf(100))
                    .divide(venda, 1, RoundingMode.HALF_UP);
            lblMargem.setText("Lucro por unidade: " + Formatador.moeda(venda.subtract(custo)) + "  (margem " + margem + "%)");
        } catch (Exception e) {
            lblMargem.setText("Valor inválido.");
        }
    }

    @FXML
    private void confirmar() {
        try {
            Produto atualizado = service.alterarPrecos(produto,
                    Conversor.paraDecimal(txtPrecoCusto.getText(), "Preço de custo"),
                    Conversor.paraDecimal(txtPrecoVenda.getText(), "Preço de venda"));
            Alertas.sucesso("Novo preço de \"" + atualizado.getNome() + "\": " + Formatador.moeda(atualizado.getPrecoVenda()));
            confirmarEFechar(txtPrecoVenda);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        fechar(txtPrecoVenda);
    }
}
