package br.com.bellagestao.controller;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.StatusAgendamento;
import br.com.bellagestao.service.AgendamentoService;
import br.com.bellagestao.service.RelatorioService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Agenda no padrão "lista + ações": filtros no topo, ações sobre o agendamento selecionado. */
public class AgendamentoController {

    @FXML private DatePicker dpInicio;
    @FXML private DatePicker dpFim;
    @FXML private ComboBox<StatusAgendamento> cbFiltroStatus;
    @FXML private Label lblSelecionado;
    @FXML private Label lblTotal;
    @FXML private Button btnEditar;
    @FXML private Button btnConcluir;
    @FXML private Button btnCancelar;

    @FXML private TableView<Agendamento> tabela;
    @FXML private TableColumn<Agendamento, String> colDataHora;
    @FXML private TableColumn<Agendamento, String> colCliente;
    @FXML private TableColumn<Agendamento, String> colServico;
    @FXML private TableColumn<Agendamento, String> colProfissional;
    @FXML private TableColumn<Agendamento, String> colStatus;
    @FXML private TableColumn<Agendamento, String> colValor;

    private final AgendamentoService service = new AgendamentoService();
    private final RelatorioService relatorioService = new RelatorioService();

    @FXML
    private void initialize() {
        Tabelas.coluna(colDataHora, a -> Formatador.dataHora(a.getDataHora()));
        Tabelas.coluna(colCliente, a -> a.getCliente().getNome());
        Tabelas.coluna(colServico, a -> a.getServico().getNome());
        Tabelas.coluna(colProfissional, a -> a.getProfissional().getNome());
        Tabelas.coluna(colStatus, Agendamento::getStatus);
        Tabelas.coluna(colValor, a -> Formatador.moeda(a.getServico().getValor()));
        tabela.setPlaceholder(new Label("Nenhum agendamento no período. Clique em \"+ Novo agendamento\"."));

        // ações só para agendamentos com status "Agendado"
        for (Button b : List.of(btnEditar, btnConcluir, btnCancelar)) {
            b.setDisable(true);
        }
        tabela.getSelectionModel().selectedItemProperty().addListener((o, a, ag) -> {
            boolean ativo = ag != null && ag.isAtivo();
            for (Button b : List.of(btnEditar, btnConcluir, btnCancelar)) {
                b.setDisable(!ativo);
            }
            lblSelecionado.setText(ag == null ? "Selecione um agendamento"
                    : Formatador.dataHora(ag.getDataHora()) + "  •  " + ag.getCliente().getNome() + "  •  " + ag.getStatus());
        });
        Tabelas.atalhos(tabela, this::editarAgendamento, this::cancelar);
        Tabelas.linhas(tabela, a -> switch (a.getStatus()) {
            case CONCLUIDO -> "linha-concluida";
            case CANCELADO -> "linha-cancelada";
            default -> null;
        }, this::editarAgendamento, new ContextMenu(
                Tabelas.item("Reagendar", this::editarAgendamento),
                Tabelas.item("Concluir atendimento", this::concluir),
                new SeparatorMenuItem(),
                Tabelas.item("Cancelar agendamento", this::cancelar)));

        cbFiltroStatus.setItems(FXCollections.observableArrayList(StatusAgendamento.values()));
        dpInicio.setValue(LocalDate.now());
        dpFim.setValue(LocalDate.now().plusDays(7));
        dpInicio.valueProperty().addListener((o, a, n) -> filtrar());
        dpFim.valueProperty().addListener((o, a, n) -> filtrar());
        filtrar();
    }

    @FXML
    private void filtrar() {
        try {
            if (dpInicio.getValue() == null || dpFim.getValue() == null || dpFim.getValue().isBefore(dpInicio.getValue())) {
                return; // período incompleto enquanto o usuário escolhe as datas
            }
            List<Agendamento> lista = service.listar(dpInicio.getValue(), dpFim.getValue(), cbFiltroStatus.getValue());
            Tabelas.atualizarMantendoSelecao(tabela, lista);
            long marcados = lista.stream().filter(Agendamento::isAtivo).count();
            lblTotal.setText(lista.size() + " agendamento(s)  •  " + marcados + " a atender");
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void verHoje() {
        dpInicio.setValue(LocalDate.now());
        dpFim.setValue(LocalDate.now());
        filtrar();
    }

    @FXML
    private void verSemana() {
        dpInicio.setValue(LocalDate.now());
        dpFim.setValue(LocalDate.now().plusDays(7));
        filtrar();
    }

    @FXML
    private void novoAgendamento() {
        abrirFormulario(null);
    }

    @FXML
    private void editarAgendamento() {
        Agendamento a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        if (!a.isAtivo()) {
            Alertas.aviso("Agendamentos concluídos ou cancelados não podem ser alterados.");
            return;
        }
        abrirFormulario(a);
    }

    private void abrirFormulario(Agendamento a) {
        AgendamentoFormController form = Janelas.abrirModal("agendamento-form.fxml",
                a == null ? "Novo agendamento" : "Reagendar",
                tabela.getScene().getWindow(), (AgendamentoFormController f) -> f.setAgendamento(a));
        if (form != null && form.isConfirmado()) {
            filtrar();
        }
    }

    @FXML
    private void concluir() {
        Agendamento a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        try {
            service.concluir(a);
            filtrar();
        } catch (Exception e) {
            Alertas.erro(e);
            filtrar();
        }
    }

    @FXML
    private void cancelar() {
        Agendamento a = tabela.getSelectionModel().getSelectedItem();
        if (a == null) {
            return;
        }
        try {
            if (Alertas.confirmar("Cancelar o agendamento de " + a.getCliente().getNome() + " em "
                    + Formatador.dataHora(a.getDataHora()) + "?")) {
                service.cancelar(a);
                filtrar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
            filtrar();
        }
    }

    @FXML
    private void gerenciarProfissionais() {
        Janelas.abrirModal("profissionais.fxml", "Profissionais", tabela.getScene().getWindow());
        filtrar();
    }

    /** PDF da agenda do dia escolhido em "De" (ou de hoje). */
    @FXML
    private void gerarRelatorioDoDia() {
        try {
            LocalDate dia = dpInicio.getValue() != null ? dpInicio.getValue() : LocalDate.now();
            Path pdf = relatorioService.gerarAgendaDoDia(dia);
            Alertas.sucesso("Relatório gerado em:\n" + pdf.toAbsolutePath());
            Arquivos.abrir(pdf);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
