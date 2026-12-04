package br.com.bellagestao.controller;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.service.CategoriaService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

public class CategoriaController {

    @FXML private TextField txtNome;
    @FXML private ListView<Categoria> lista;
    @FXML private Label lblModo;

    private final CategoriaService service = new CategoriaService();
    private Categoria selecionada;

    @FXML
    private void initialize() {
        lista.getSelectionModel().selectedItemProperty().addListener((o, a, c) -> {
            if (c != null) {
                selecionada = c;
                txtNome.setText(c.getNome());
                lblModo.setText("EDITANDO: " + c.getNome());
            }
        });
        carregar();
    }

    private void carregar() {
        try {
            lista.setItems(FXCollections.observableArrayList(service.listar()));
            lista.refresh();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void novo() {
        selecionada = null;
        lista.getSelectionModel().clearSelection();
        txtNome.clear();
        lblModo.setText("NOVA CATEGORIA");
        txtNome.requestFocus();
    }

    @FXML
    private void salvar() {
        try {
            Categoria c = selecionada == null ? new Categoria() : selecionada;
            c.setNome(txtNome.getText());
            service.salvar(c);
            novo();
            carregar();
        } catch (Exception e) {
            Alertas.erro(e);
            carregar();
        }
    }

    @FXML
    private void excluir() {
        try {
            if (selecionada == null) {
                Alertas.aviso("Selecione uma categoria na lista.");
                return;
            }
            if (Alertas.confirmar("Excluir a categoria \"" + selecionada.getNome() + "\"?")) {
                service.excluir(selecionada);
                novo();
                carregar();
            }
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }
}
