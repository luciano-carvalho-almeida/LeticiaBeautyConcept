package br.com.bellagestao.controller;

import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.service.ProfissionalService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Profissionais no padrão "lista + ações" (janela aberta pela tela de Agendamentos). */
public class ProfissionalController {

    @FXML private TextField txtPesquisa;
    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnEditar;
    @FXML private Button btnAtivar;
    @FXML private Button btnExcluir;

    @FXML private TableView<Profissional> tabela;
    @FXML private TableColumn<Profissional, String> colNome;
    @FXML private TableColumn<Profissional, String> colEspecialidade;
    @FXML private TableColumn<Profissional, String> colTelefone;
    @FXML private TableColumn<Profissional, String> colEmail;
    @FXML private TableColumn<Profissional, String> colStatus;

    private final ProfissionalService service = new ProfissionalService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colNome, Profissional::getNome);
        Tabelas.coluna(colEspecialidade, Profissional::getEspecialidade);
        Tabelas.coluna(colTelefone, Profissional::getTelefone);
        Tabelas.coluna(colEmail, Profissional::getEmail);
        Tabelas.coluna(colStatus, p -> p.isAtivo() ? "Ativa" : "Inativa");
        tabela.setPlaceholder(new Label("Nenhuma profissional cadastrada."));

        Tabelas.habilitarComSelecao(tabela, btnEditar, btnAtivar, btnExcluir);
        Tabelas.atalhos(tabela, this::editarProfissional, this::excluirProfissional);
        Tabelas.linhas(tabela, p -> p.isAtivo() ? null : "linha-cancelada", this::editarProfissional, new ContextMenu(
                Tabelas.item("Editar", this::editarProfissional),
                Tabelas.item("Ativar / Desativar", this::alternarAtivo),
                new SeparatorMenuItem(),
                Tabelas.item("Excluir", this::excluirProfissional)));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, p) -> {
            lblSelecionado.setText(p == null ? "Selecione uma profissional" : p.getNome() + "  •  " + p.getEspecialidade());
            btnAtivar.setText(p != null && p.isAtivo() ? "Desativar" : "Ativar");
        });

        txtPesquisa.textProperty().addListener((o, a, n) -> pesquisar());
        pesquisar();
    }

    @FXML
    private void pesquisar() {
        try {
            List<Profissional> lista = service.pesquisar(txtPesquisa.getText());
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            lblTotal.setText(lista.size() + " profissional(is)");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novoProfissional() {
        abrirFormulario(null);
    }

    @FXML
    private void editarProfissional() {
        Profissional p = tabela.getSelectionModel().getSelectedItem();
        if (p != null) {
            abrirFormulario(p);
        }
    }

    private void abrirFormulario(Profissional p) {
        ProfissionalFormController form = Janelas.abrirModal("profissional-form.fxml",
                p == null ? "Nova profissional" : "Editar profissional",
                tabela.getScene().getWindow(), (ProfissionalFormController f) -> f.setProfissional(p));
        if (form != null && form.isConfirmado()) {
            pesquisar();
        }
    }

    @FXML
    private void alternarAtivo() {
        Profissional p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        try {
            Profissional atualizado = service.alternarAtivo(p);
            Alertas.sucesso(atualizado.getNome() + (atualizado.isAtivo() ? " está ativa e aparece na agenda."
                    : " foi desativada e não aparece mais na agenda."));
            pesquisar();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluirProfissional() {
        Profissional p = tabela.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        try {
            if (Alertas.confirmar("Excluir a profissional \"" + p.getNome() + "\"?")) {
                service.excluir(p);
                pesquisar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
