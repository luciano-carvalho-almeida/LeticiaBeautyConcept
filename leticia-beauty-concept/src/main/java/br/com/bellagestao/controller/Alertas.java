package br.com.bellagestao.controller;

import br.com.bellagestao.repository.BancoDadosException;
import br.com.bellagestao.model.NegocioException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * Mensagens padronizadas ao usuário.
 */
public final class Alertas {

    private static final Logger LOG = LoggerFactory.getLogger(Alertas.class);

    private Alertas() {
    }

    public static void sucesso(String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, "Tudo certo", mensagem);
    }

    public static void aviso(String mensagem) {
        mostrar(Alert.AlertType.WARNING, "Atenção", mensagem);
    }

    public static void erro(String mensagem) {
        mostrar(Alert.AlertType.ERROR, "Erro", mensagem);
    }

    /** Trata qualquer exceção vinda das camadas inferiores. */
    public static void erro(Exception e) {
        if (e instanceof NegocioException) {
            aviso(e.getMessage());
        } else if (e instanceof BancoDadosException) {
            erro(e.getMessage());
        } else {
            LOG.error("Erro inesperado", e);
            erro("Ocorreu um erro inesperado: " + e.getMessage());
        }
    }

    public static boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmação");
        a.setHeaderText(null);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    /** Janela com texto longo (históricos). */
    public static void texto(String titulo, String conteudo) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titulo);
        a.setHeaderText(titulo);
        TextArea area = new TextArea(conteudo);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefSize(560, 360);
        a.getDialogPane().setContent(area);
        a.showAndWait();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert a = new Alert(tipo, mensagem, ButtonType.OK);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
