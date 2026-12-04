package br.com.bellagestao.controller;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.CategoriaService;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ProdutoService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Formulário de cadastro/edição de produto (janela modal).
 * Na edição o estoque fica bloqueado: ele muda por "Ajustar estoque" ou por venda.
 */
public class ProdutoFormController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNome;
    @FXML private ComboBox<Categoria> cbCategoria;
    @FXML private TextField txtMarca;
    @FXML private TextArea txtDescricao;
    @FXML private TextField txtPrecoCusto;
    @FXML private TextField txtPrecoVenda;
    @FXML private Label lblEstoque;
    @FXML private TextField txtEstoque;
    @FXML private TextField txtEstoqueMinimo;
    @FXML private DatePicker dpValidade;
    @FXML private Label lblDicaEstoque;

    private final ProdutoService service = new ProdutoService();
    private final CategoriaService categoriaService = new CategoriaService();
    private Produto produto;

    @FXML
    private void initialize() {
        carregarCategorias();
    }

    /** null = novo produto. */
    public void setProduto(Produto p) {
        this.produto = p;
        if (p == null) {
            lblTitulo.setText("Novo produto");
            return;
        }
        lblTitulo.setText("Editar produto");
        txtNome.setText(p.getNome());
        cbCategoria.setValue(p.getCategoria());
        txtMarca.setText(p.getMarca());
        txtDescricao.setText(p.getDescricao());
        txtPrecoCusto.setText(Formatador.decimal(p.getPrecoCusto()));
        txtPrecoVenda.setText(Formatador.decimal(p.getPrecoVenda()));
        txtEstoque.setText(String.valueOf(p.getQuantidadeEstoque()));
        txtEstoque.setDisable(true);
        lblEstoque.setText("Estoque atual");
        lblDicaEstoque.setText("Para mudar o estoque use \"Ajustar estoque\".");
        txtEstoqueMinimo.setText(String.valueOf(p.getEstoqueMinimo()));
        dpValidade.setValue(p.getDataValidade());
    }

    private void carregarCategorias() {
        try {
            Categoria atual = cbCategoria.getValue();
            cbCategoria.setItems(FXCollections.observableArrayList(categoriaService.listar()));
            cbCategoria.setValue(atual);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novaCategoria() {
        Janelas.abrirModal("categorias.fxml", "Categorias de produtos", txtNome.getScene().getWindow());
        carregarCategorias();
    }

    @FXML
    private void salvar() {
        try {
            Produto p = produto == null ? new Produto() : produto;
            p.setNome(txtNome.getText());
            p.setCategoria(cbCategoria.getValue());
            p.setMarca(txtMarca.getText());
            p.setDescricao(txtDescricao.getText());
            p.setPrecoCusto(Conversor.paraDecimal(txtPrecoCusto.getText(), "Preço de custo"));
            p.setPrecoVenda(Conversor.paraDecimal(txtPrecoVenda.getText(), "Preço de venda"));
            if (p.isNova()) {
                p.setQuantidadeEstoque(Conversor.paraInteiro(txtEstoque.getText(), "Estoque inicial"));
            }
            p.setEstoqueMinimo(Conversor.paraInteiro(txtEstoqueMinimo.getText(), "Estoque mínimo"));
            p.setDataValidade(dpValidade.getValue());
            service.salvar(p);
            confirmarEFechar(txtNome);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        fechar(txtNome);
    }
}
