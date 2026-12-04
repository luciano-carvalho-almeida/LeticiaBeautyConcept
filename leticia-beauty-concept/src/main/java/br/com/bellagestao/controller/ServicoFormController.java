package br.com.bellagestao.controller;

import br.com.bellagestao.model.Servico;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ServicoService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/** Cadastro/edição de serviço (janela modal). */
public class ServicoFormController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNome;
    @FXML private TextArea txtDescricao;
    @FXML private TextField txtValor;
    @FXML private TextField txtDuracao;
    @FXML private CheckBox chkAtivo;

    private final ServicoService service = new ServicoService();
    private Servico servico;

    /** null = novo serviço. */
    public void setServico(Servico s) {
        this.servico = s;
        lblTitulo.setText(s == null ? "Novo serviço" : "Editar serviço");
        if (s == null) {
            txtDuracao.setText("60");
            chkAtivo.setSelected(true);
            return;
        }
        txtNome.setText(s.getNome());
        txtDescricao.setText(s.getDescricao());
        txtValor.setText(Formatador.decimal(s.getValor()));
        txtDuracao.setText(String.valueOf(s.getDuracaoMinutos()));
        chkAtivo.setSelected(s.isAtivo());
    }

    @FXML
    private void salvar() {
        try {
            Servico s = servico == null ? new Servico() : servico;
            s.setNome(txtNome.getText());
            s.setDescricao(txtDescricao.getText());
            s.setValor(Conversor.paraDecimal(txtValor.getText(), "Valor"));
            s.setDuracaoMinutos(Conversor.paraInteiro(txtDuracao.getText(), "Duração"));
            s.setAtivo(chkAtivo.isSelected());
            service.salvar(s);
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
