package br.com.bellagestao.controller;

import br.com.bellagestao.model.Servico;
import br.com.bellagestao.service.ServicoService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/** Serviços no padrão "lista + ações". */
public class ServicoController {

    @FXML private TextField txtPesquisa;
    @FXML private CheckBox chkSomenteAtivos;
    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnEditar;
    @FXML private Button btnValor;
    @FXML private Button btnAtivar;
    @FXML private Button btnExcluir;

    @FXML private TableView<Servico> tabela;
    @FXML private TableColumn<Servico, String> colNome;
    @FXML private TableColumn<Servico, String> colDescricao;
    @FXML private TableColumn<Servico, String> colValor;
    @FXML private TableColumn<Servico, String> colDuracao;
    @FXML private TableColumn<Servico, String> colStatus;

    private final ServicoService service = new ServicoService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colNome, Servico::getNome);
        Tabelas.coluna(colDescricao, Servico::getDescricao);
        Tabelas.coluna(colValor, s -> Formatador.moeda(s.getValor()));
        Tabelas.coluna(colDuracao, s -> s.getDuracaoMinutos() + " min");
        Tabelas.coluna(colStatus, Servico::getStatus);
        tabela.setPlaceholder(new Label("Nenhum serviço encontrado. Clique em \"+ Novo serviço\"."));

        Tabelas.habilitarComSelecao(tabela, btnEditar, btnValor, btnAtivar, btnExcluir);
        Tabelas.atalhos(tabela, this::editarServico, this::excluirServico);
        // serviço inativo aparece em cinza (mesma classe dos agendamentos cancelados)
        Tabelas.linhas(tabela, s -> s.isAtivo() ? null : "linha-cancelada", this::editarServico, new ContextMenu(
                Tabelas.item("Editar", this::editarServico),
                Tabelas.item("Alterar valor", this::alterarValor),
                Tabelas.item("Ativar / Desativar", this::alternarAtivo),
                new SeparatorMenuItem(),
                Tabelas.item("Excluir", this::excluirServico)));
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, s) -> {
            lblSelecionado.setText(s == null ? "Selecione um serviço"
                    : s.getNome() + "  •  " + Formatador.moeda(s.getValor()) + "  •  " + s.getDuracaoMinutos() + " min");
            btnAtivar.setText(s != null && s.isAtivo() ? "Desativar" : "Ativar");
        });

        txtPesquisa.textProperty().addListener((o, a, n) -> pesquisar());
        pesquisar();
    }

    @FXML
    private void pesquisar() {
        try {
            List<Servico> lista = service.pesquisar(txtPesquisa.getText());
            if (chkSomenteAtivos.isSelected()) {
                lista = lista.stream().filter(Servico::isAtivo).toList();
            }
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            lblTotal.setText(lista.size() + " serviço(s)");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novoServico() {
        abrirFormulario(null);
    }

    @FXML
    private void editarServico() {
        Servico s = selecionado();
        if (s != null) {
            abrirFormulario(s);
        }
    }

    private void abrirFormulario(Servico s) {
        ServicoFormController form = Janelas.abrirModal("servico-form.fxml", s == null ? "Novo serviço" : "Editar serviço",
                tabela.getScene().getWindow(), (ServicoFormController f) -> f.setServico(s));
        if (form != null && form.isConfirmado()) {
            pesquisar();
        }
    }

    @FXML
    private void alterarValor() {
        Servico s = selecionado();
        if (s == null) {
            return;
        }
        ServicoValorController dialogo = Janelas.abrirModal("servico-valor.fxml", "Alterar valor",
                tabela.getScene().getWindow(), (ServicoValorController d) -> d.setServico(s));
        if (dialogo != null && dialogo.isConfirmado()) {
            pesquisar();
        }
    }

    @FXML
    private void alternarAtivo() {
        Servico s = selecionado();
        if (s == null) {
            return;
        }
        try {
            Servico atualizado = service.alternarAtivo(s);
            Alertas.sucesso("\"" + atualizado.getNome() + "\" agora está " + atualizado.getStatus().toLowerCase() + ".");
            pesquisar();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void excluirServico() {
        Servico s = selecionado();
        if (s == null) {
            return;
        }
        try {
            if (Alertas.confirmar("Excluir o serviço \"" + s.getNome() + "\"?")) {
                service.excluir(s);
                pesquisar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    private Servico selecionado() {
        return tabela.getSelectionModel().getSelectedItem();
    }
}
