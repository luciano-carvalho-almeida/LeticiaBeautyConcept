package br.com.bellagestao.controller;

import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.service.ProfissionalService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Cadastro/edição de profissional (janela modal). */
public class ProfissionalFormController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtEspecialidade;
    @FXML private CheckBox chkAtivo;

    private final ProfissionalService service = new ProfissionalService();
    private Profissional profissional;

    /** null = nova profissional. */
    public void setProfissional(Profissional p) {
        this.profissional = p;
        lblTitulo.setText(p == null ? "Nova profissional" : "Editar profissional");
        if (p == null) {
            chkAtivo.setSelected(true);
            return;
        }
        txtNome.setText(p.getNome());
        txtCpf.setText(Formatador.cpf(p.getCpf()));
        txtTelefone.setText(p.getTelefone());
        txtEmail.setText(p.getEmail());
        txtEspecialidade.setText(p.getEspecialidade());
        chkAtivo.setSelected(p.isAtivo());
    }

    @FXML
    private void salvar() {
        try {
            Profissional p = profissional == null ? new Profissional() : profissional;
            p.setNome(txtNome.getText());
            p.setCpf(txtCpf.getText());
            p.setTelefone(txtTelefone.getText());
            p.setEmail(txtEmail.getText());
            p.setEspecialidade(txtEspecialidade.getText());
            p.setAtivo(chkAtivo.isSelected());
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
