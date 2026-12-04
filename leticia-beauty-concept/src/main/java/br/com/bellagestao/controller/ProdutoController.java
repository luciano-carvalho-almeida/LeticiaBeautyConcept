package br.com.bellagestao.controller;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.service.CategoriaService;
import br.com.bellagestao.service.ProdutoService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.util.List;

/**
 * Tela de Produtos no padrão "lista + ações":
 * a tabela ocupa a tela; cada ação (novo, editar, estoque, preço, venda, excluir)
 * tem seu botão e abre uma janela curta e focada.
 */
public class ProdutoController {

    @FXML private TextField txtPesquisa;
    @FXML private ComboBox<Categoria> cbFiltroCategoria;
    @FXML private CheckBox chkSomenteAlertas;

    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnEditar;
    @FXML private Button btnEstoque;
    @FXML private Button btnPreco;
    @FXML private Button btnVenda;
    @FXML private Button btnExcluir;

    @FXML private TableView<Produto> tabela;
    @FXML private TableColumn<Produto, String> colNome;
    @FXML private TableColumn<Produto, String> colCategoria;
    @FXML private TableColumn<Produto, String> colMarca;
    @FXML private TableColumn<Produto, String> colPrecoVenda;
    @FXML private TableColumn<Produto, String> colEstoque;
    @FXML private TableColumn<Produto, String> colMinimo;
    @FXML private TableColumn<Produto, String> colValidade;
    @FXML private TableColumn<Produto, String> colSituacao;

    private final ProdutoService service = new ProdutoService();
    private final CategoriaService categoriaService = new CategoriaService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colNome, Produto::getNome);
        Tabelas.coluna(colCategoria, Produto::getCategoria);
        Tabelas.coluna(colMarca, Produto::getMarca);
        Tabelas.coluna(colPrecoVenda, p -> Formatador.moeda(p.getPrecoVenda()));
        Tabelas.coluna(colEstoque, Produto::getQuantidadeEstoque);
        Tabelas.coluna(colMinimo, Produto::getEstoqueMinimo);
        Tabelas.coluna(colValidade, p -> Formatador.data(p.getDataValidade()));
        Tabelas.coluna(colSituacao, ProdutoController::situacao);
        colSituacao.setCellFactory(c -> new CelulaSituacao());

        Tabelas.habilitarComSelecao(tabela, btnEditar, btnEstoque, btnPreco, btnVenda, btnExcluir);
        Tabelas.atalhos(tabela, this::editarProduto, this::excluirProduto);
        Tabelas.linhas(tabela, p -> temAlerta(p) ? "linha-alerta" : null, this::editarProduto, new ContextMenu(
                Tabelas.item("Editar", this::editarProduto),
                Tabelas.item("Ajustar estoque", this::ajustarEstoque),
                Tabelas.item("Alterar preço", this::alterarPreco),
                Tabelas.item("Registrar venda", this::registrarVenda),
                new SeparatorMenuItem(),
                Tabelas.item("Excluir", this::excluirProduto)));
        tabela.setPlaceholder(new Label("Nenhum produto encontrado. Clique em \"+ Novo produto\"."));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, p) ->
                lblSelecionado.setText(p == null ? "Selecione um produto"
                        : p.getNome() + "  •  estoque " + p.getQuantidadeEstoque()
                        + "  •  " + Formatador.moeda(p.getPrecoVenda())));

        // busca ao vivo enquanto digita
        txtPesquisa.textProperty().addListener((o, a, n) -> pesquisar());

        carregarCategorias();
        pesquisar();
    }

    // ---------- lista e filtros ----------

    @FXML
    private void pesquisar() {
        try {
            List<Produto> lista = service.pesquisar(txtPesquisa.getText(), cbFiltroCategoria.getValue());
            if (chkSomenteAlertas.isSelected()) {
                lista = lista.stream().filter(ProdutoController::temAlerta).toList();
            }
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            long alertas = lista.stream().filter(ProdutoController::temAlerta).count();
            lblTotal.setText(lista.size() + " produto(s)" + (alertas > 0 ? "  •  " + alertas + " em alerta" : ""));
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void limparFiltros() {
        txtPesquisa.clear();
        cbFiltroCategoria.getSelectionModel().clearSelection();
        cbFiltroCategoria.setValue(null);
        chkSomenteAlertas.setSelected(false);
        pesquisar();
    }

    private void carregarCategorias() {
        try {
            cbFiltroCategoria.setItems(FXCollections.observableArrayList(categoriaService.listar()));
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    // ---------- ações ----------

    @FXML
    private void novoProduto() {
        ProdutoFormController form = Janelas.abrirModal("produto-form.fxml", "Novo produto",
                tabela.getScene().getWindow(), (ProdutoFormController c) -> c.setProduto(null));
        depoisDoDialogo(form);
    }

    @FXML
    private void editarProduto() {
        Produto p = selecionado();
        if (p == null) {
            return;
        }
        ProdutoFormController form = Janelas.abrirModal("produto-form.fxml", "Editar produto",
                tabela.getScene().getWindow(), (ProdutoFormController c) -> c.setProduto(recarregar(p)));
        depoisDoDialogo(form);
    }

    @FXML
    private void ajustarEstoque() {
        Produto p = selecionado();
        if (p == null) {
            return;
        }
        AjusteEstoqueController dialogo = Janelas.abrirModal("ajuste-estoque.fxml", "Ajustar estoque",
                tabela.getScene().getWindow(), (AjusteEstoqueController c) -> c.setProduto(recarregar(p)));
        depoisDoDialogo(dialogo);
    }

    @FXML
    private void alterarPreco() {
        Produto p = selecionado();
        if (p == null) {
            return;
        }
        AlterarPrecoController dialogo = Janelas.abrirModal("alterar-preco.fxml", "Alterar preço",
                tabela.getScene().getWindow(), (AlterarPrecoController c) -> c.setProduto(recarregar(p)));
        depoisDoDialogo(dialogo);
    }

    @FXML
    private void registrarVenda() {
        Produto p = selecionado();
        if (p == null) {
            return;
        }
        if (p.getQuantidadeEstoque() == 0) {
            Alertas.aviso("\"" + p.getNome() + "\" está sem estoque. Use \"Ajustar estoque\" para dar entrada.");
            return;
        }
        VendaRapidaController dialogo = Janelas.abrirModal("venda-rapida.fxml", "Registrar venda",
                tabela.getScene().getWindow(), (VendaRapidaController c) -> c.setProduto(recarregar(p)));
        depoisDoDialogo(dialogo);
    }

    @FXML
    private void excluirProduto() {
        Produto p = selecionado();
        if (p == null) {
            return;
        }
        try {
            if (Alertas.confirmar("Excluir o produto \"" + p.getNome() + "\"?")) {
                service.excluir(p);
                pesquisar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void gerenciarCategorias() {
        Janelas.abrirModal("categorias.fxml", "Categorias de produtos", tabela.getScene().getWindow());
        carregarCategorias();
        pesquisar();
    }

    // ---------- auxiliares ----------

    /** Depois de qualquer janela confirmada, recarrega a lista do banco (valores atualizados). */
    private void depoisDoDialogo(DialogoBase dialogo) {
        if (dialogo != null && dialogo.isConfirmado()) {
            carregarCategorias();
            pesquisar();
        }
    }

    private Produto selecionado() {
        return tabela.getSelectionModel().getSelectedItem();
    }

    /** Usa os valores atuais do banco (o estoque pode ter mudado por uma venda). */
    private Produto recarregar(Produto p) {
        try {
            return service.buscarPorId(p.getId());
        } catch (Exception e) {
            return p;
        }
    }

    private static boolean temAlerta(Produto p) {
        return p.isEstoqueBaixo() || p.isProximoDoVencimento(ProdutoService.DIAS_ALERTA_VENCIMENTO);
    }

    private static String situacao(Produto p) {
        LocalDate hoje = LocalDate.now();
        if (p.getQuantidadeEstoque() == 0) {
            return "Sem estoque";
        }
        if (p.isEstoqueBaixo()) {
            return "Estoque baixo";
        }
        if (p.getDataValidade() != null && p.getDataValidade().isBefore(hoje)) {
            return "Vencido";
        }
        if (p.isProximoDoVencimento(ProdutoService.DIAS_ALERTA_VENCIMENTO)) {
            return "Vence em breve";
        }
        return "OK";
    }

    /** Célula da coluna Situação com cor conforme a gravidade (classes CSS). */
    private static class CelulaSituacao extends TableCell<Produto, String> {
        @Override
        protected void updateItem(String texto, boolean vazio) {
            super.updateItem(texto, vazio);
            getStyleClass().removeAll("situacao-ok", "situacao-alerta", "situacao-critico");
            if (vazio || texto == null) {
                setText(null);
                return;
            }
            setText(texto);
            switch (texto) {
                case "OK" -> getStyleClass().add("situacao-ok");
                case "Sem estoque", "Vencido" -> getStyleClass().add("situacao-critico");
                default -> getStyleClass().add("situacao-alerta");
            }
        }
    }
}
