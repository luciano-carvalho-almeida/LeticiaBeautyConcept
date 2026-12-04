package br.com.bellagestao.controller;

import br.com.bellagestao.model.Servico;
import br.com.bellagestao.service.Conversor;
import br.com.bellagestao.service.ServicoService;
import br.com.bellagestao.util.Formatador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/** Alteração rápida do valor de um serviço. */
public class ServicoValorController extends DialogoBase {

    @FXML private Label lblTitulo;
    @FXML private Label lblServico;
    @FXML private TextField txtValor;
    @FXML private Label lblAnterior;

    private final ServicoService service = new ServicoService();
    private Servico servico;

    public void setServico(Servico s) {
        this.servico = s;
        lblServico.setText(s.getNome());
        lblAnterior.setText("Valor atual: " + Formatador.moeda(s.getValor()));
        txtValor.setText(Formatador.decimal(s.getValor()));
    }

    @FXML
    private void salvar() {
        try {
            Servico atualizado = service.alterarValor(servico, Conversor.paraDecimal(txtValor.getText(), "Valor"));
            Alertas.sucesso("Novo valor de \"" + atualizado.getNome() + "\": " + Formatador.moeda(atualizado.getValor()));
            confirmarEFechar(txtValor);
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void cancelar() {
        fechar(txtValor);
    }
}
