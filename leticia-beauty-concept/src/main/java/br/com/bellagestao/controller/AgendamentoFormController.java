package br.com.bellagestao.controller;

import br.com.bellagestao.model.Agendamento;
import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.model.Servico;
import br.com.bellagestao.service.AgendamentoService;
import br.com.bellagestao.service.ClienteService;
import br.com.bellagestao.service.ProfissionalService;
import br.com.bellagestao.service.ServicoService;
import br.com.bellagestao.util.Formatador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Marcar ou reagendar um atendimento (janela modal).
 * O combo de horário só mostra horários livres da profissional.
 */
public class AgendamentoFormController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<Servico> cbServico;
    @FXML private ComboBox<Profissional> cbProfissional;
    @FXML private DatePicker dpData;
    @FXML private ComboBox<LocalTime> cbHorario;
    @FXML private Label lblDisponibilidade;
    @FXML private TextField txtObservacao;

    private final AgendamentoService service = new AgendamentoService();
    private final ClienteService clienteService = new ClienteService();
    private final ServicoService servicoService = new ServicoService();
    private final ProfissionalService profissionalService = new ProfissionalService();
    private Agendamento agendamento;

    @FXML
    private void initialize() {
        try {
            cbCliente.setItems(FXCollections.observableArrayList(clienteService.listar()));
            cbServico.setItems(FXCollections.observableArrayList(servicoService.listarAtivos()));
            cbProfissional.setItems(FXCollections.observableArrayList(profissionalService.listarAtivos()));
        } catch (Exception e) {
            Alertas.erro(e);
        }
        dpData.setValue(LocalDate.now());
        // serviço, profissional ou data mudou -> recalcula os horários livres
        cbServico.valueProperty().addListener((o, a, n) -> atualizarHorarios());
        cbProfissional.valueProperty().addListener((o, a, n) -> atualizarHorarios());
        dpData.valueProperty().addListener((o, a, n) -> atualizarHorarios());
    }

    /** null = novo agendamento. */
    public void setAgendamento(Agendamento a) {
        this.agendamento = a;
        lblTitulo.setText(a == null ? "Novo agendamento" : "Reagendar");
        if (a == null) {
            if (cbProfissional.getItems().size() == 1) {
                cbProfissional.setValue(cbProfissional.getItems().get(0)); // só a Letícia: já vem escolhida
            }
            return;
        }
        cbCliente.setValue(a.getCliente());
        cbServico.setValue(a.getServico());
        cbProfissional.setValue(a.getProfissional());
        dpData.setValue(a.getDataHora().toLocalDate());
        cbHorario.setValue(a.getDataHora().toLocalTime());
        txtObservacao.setText(a.getObservacao());
    }

    private void atualizarHorarios() {
        try {
            Long ignorar = agendamento == null ? null : agendamento.getId();
            LocalTime escolhido = cbHorario.getValue();
            List<LocalTime> livres = service.horariosDisponiveis(
                    cbProfissional.getValue(), cbServico.getValue(), dpData.getValue(), ignorar);
            cbHorario.setItems(FXCollections.observableArrayList(livres));
            if (escolhido != null && livres.contains(escolhido)) {
                cbHorario.setValue(escolhido);
            }
            if (cbProfissional.getValue() == null || cbServico.getValue() == null || dpData.getValue() == null) {
                lblDisponibilidade.setText("Escolha serviço, profissional e data para ver os horários livres.");
            } else if (livres.isEmpty()) {
                lblDisponibilidade.setText("Sem horários livres para esta profissional nesta data.");
            } else {
                lblDisponibilidade.setText(livres.size() + " horário(s) livre(s). Duração do serviço: "
                        + cbServico.getValue().getDuracaoMinutos() + " min, valor "
                        + Formatador.moeda(cbServico.getValue().getValor()) + ".");
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void salvar() {
        try {
            if (dpData.getValue() == null) {
                throw new NegocioException("Selecione a data.");
            }
            if (cbHorario.getValue() == null) {
                throw new NegocioException("Selecione um horário livre.");
            }
            Agendamento a = agendamento == null ? new Agendamento() : agendamento;
            a.setCliente(cbCliente.getValue());
            a.setServico(cbServico.getValue());
            a.setProfissional(cbProfissional.getValue());
            a.setDataHora(dpData.getValue().atTime(cbHorario.getValue()));
            a.setObservacao(txtObservacao.getText());
            service.salvar(a);
            Alertas.sucesso("Horário marcado: " + Formatador.dataHora(a.getDataHora()) + ".");
            confirmarEFechar(cbCliente);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        fechar(cbCliente);
    }
}
