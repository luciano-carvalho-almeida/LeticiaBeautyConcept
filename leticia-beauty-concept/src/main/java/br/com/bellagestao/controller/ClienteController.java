package br.com.bellagestao.controller;

import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.service.ClienteService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Clientes no padrão "lista + ações". */
public class ClienteController {

    @FXML private TextField txtPesquisa;
    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnEditar;
    @FXML private Button btnHistorico;
    @FXML private Button btnExcluir;

    @FXML private TableView<Cliente> tabela;
    @FXML private TableColumn<Cliente, String> colNome;
    @FXML private TableColumn<Cliente, String> colCpf;
    @FXML private TableColumn<Cliente, String> colTelefone;
    @FXML private TableColumn<Cliente, String> colEmail;
    @FXML private TableColumn<Cliente, String> colCadastro;

    private final ClienteService service = new ClienteService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colNome, Cliente::getNome);
        Tabelas.coluna(colCpf, c -> Formatador.cpf(c.getCpf()));
        Tabelas.coluna(colTelefone, Cliente::getTelefone);
        Tabelas.coluna(colEmail, Cliente::getEmail);
        Tabelas.coluna(colCadastro, c -> Formatador.data(c.getDataCadastro()));
        tabela.setPlaceholder(new Label("Nenhum cliente encontrado. Clique em \"+ Novo cliente\"."));

        Tabelas.habilitarComSelecao(tabela, btnEditar, btnHistorico, btnExcluir);
        Tabelas.atalhos(tabela, this::editarCliente, this::excluirCliente);
        Tabelas.linhas(tabela, null, this::editarCliente, new ContextMenu(
                Tabelas.item("Editar", this::editarCliente),
                Tabelas.item("Histórico", this::verHistorico),
                new SeparatorMenuItem(),
                Tabelas.item("Excluir", this::excluirCliente)));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, c) ->
                lblSelecionado.setText(c == null ? "Selecione um cliente" : c.getNome() + "  •  " + c.getTelefone()));

        txtPesquisa.textProperty().addListener((o, a, n) -> pesquisar());
        pesquisar();
    }

    @FXML
    private void pesquisar() {
        try {
            List<Cliente> lista = service.pesquisar(txtPesquisa.getText());
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            lblTotal.setText(lista.size() + " cliente(s)");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novoCliente() {
        abrirFormulario(null);
    }

    @FXML
    private void editarCliente() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c != null) {
            abrirFormulario(c);
        }
    }

    private void abrirFormulario(Cliente c) {
        ClienteFormController form = Janelas.abrirModal("cliente-form.fxml", c == null ? "Novo cliente" : "Editar cliente",
                tabela.getScene().getWindow(), (ClienteFormController f) -> f.setCliente(c));
        if (form != null && form.isConfirmado()) {
            pesquisar();
        }
    }

    @FXML
    private void verHistorico() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) {
            return;
        }
        try {
            Alertas.texto("Histórico de " + c.getNome(), service.historico(c));
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluirCliente() {
        Cliente c = tabela.getSelectionModel().getSelectedItem();
        if (c == null) {
            return;
        }
        try {
            if (Alertas.confirmar("Excluir o cliente \"" + c.getNome() + "\"?")) {
                service.excluir(c);
                pesquisar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
