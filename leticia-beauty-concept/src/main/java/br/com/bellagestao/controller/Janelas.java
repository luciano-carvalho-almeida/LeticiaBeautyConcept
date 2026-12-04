package br.com.bellagestao.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

/**
 * Abre telas FXML em janelas modais (a janela de trás fica bloqueada até fechar).
 */
public final class Janelas {

    private Janelas() {
    }

    public static void abrirModal(String fxml, String titulo, Window dona) {
        abrirModal(fxml, titulo, dona, null);
    }

    /**
     * Abre o FXML, deixa o chamador preparar o controller (ex.: passar o produto)
     * e devolve o controller depois que a janela fecha (para saber se confirmou).
     */
    public static <C> C abrirModal(String fxml, String titulo, Window dona, Consumer<C> preparar) {
        try {
            FXMLLoader loader = new FXMLLoader(Janelas.class.getResource("/view/" + fxml));
            Parent raiz = loader.load();
            C controller = loader.getController();
            if (preparar != null) {
                preparar.accept(controller);
            }
            Stage stage = new Stage();
            stage.initOwner(dona);
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setTitle(titulo);
            stage.setResizable(false);
            stage.setScene(new Scene(raiz));
            stage.showAndWait();
            return controller;
        } catch (IOException e) {
            Alertas.erro("Não foi possível abrir a tela " + fxml + ": " + e.getMessage());
            return null;
        }
    }
}
