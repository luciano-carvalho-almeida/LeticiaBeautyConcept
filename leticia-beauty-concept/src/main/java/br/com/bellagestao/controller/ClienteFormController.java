package br.com.bellagestao.controller;

import br.com.bellagestao.model.Cliente;
import br.com.bellagestao.service.ClienteService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Cadastro/edição de cliente (janela modal). */
public class ClienteFormController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private TextField txtEndereco;

    private final ClienteService service = new ClienteService();
    private Cliente cliente;

    /** null = novo cliente. */
    public void setCliente(Cliente c) {
        this.cliente = c;
        lblTitulo.setText(c == null ? "Novo cliente" : "Editar cliente");
        if (c != null) {
            txtNome.setText(c.getNome());
            txtCpf.setText(Formatador.cpf(c.getCpf()));
            txtTelefone.setText(c.getTelefone());
            txtEmail.setText(c.getEmail());
            txtEndereco.setText(c.getEndereco());
        }
    }

    @FXML
    private void salvar() {
        try {
            Cliente c = cliente == null ? new Cliente() : cliente;
            c.setNome(txtNome.getText());
            c.setCpf(txtCpf.getText());
            c.setTelefone(txtTelefone.getText());
            c.setEmail(txtEmail.getText());
            c.setEndereco(txtEndereco.getText());
            service.salvar(c);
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
