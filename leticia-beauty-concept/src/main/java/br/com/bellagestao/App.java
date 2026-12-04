package br.com.bellagestao;

import br.com.bellagestao.config.DatabaseConfig;
import br.com.bellagestao.config.JPAUtil;
import br.com.bellagestao.controller.Alertas;
import br.com.bellagestao.repository.BancoDadosException;
import br.com.bellagestao.service.DadosIniciaisService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;

public class App extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(App.class);

    public static final String EMPRESA = "Letícia Beauty Concept";
    public static final String SUBTITULO = "Esteticista e Cosmetóloga";

    /** Altura aproximada da barra de título do Windows. */
    private static final double BORDA_TITULO = 40;

    @Override
    public void start(Stage stage) throws Exception {
        try {
            // pasta do banco H2 e dos backups: ~/.bellagestao
            Files.createDirectories(DatabaseConfig.getPastaSistema().resolve("dados"));
            JPAUtil.getFactory();                         // conecta ao banco antes de abrir a janela
            new DadosIniciaisService().carregarSeVazio(); // 1ª execução: categorias, serviços e profissional
        } catch (BancoDadosException e) {
            Alertas.erro(e.getMessage());
            Platform.exit();
            return;
        }

        Parent raiz = FXMLLoader.load(App.class.getResource("/view/main.fxml"));
        // a janela nunca passa da área útil do monitor (descontada a barra de tarefas);
        // notebooks com 1366x768 ou escala 125%/150% abrem a janela já maximizada
        Rectangle2D tela = Screen.getPrimary().getVisualBounds();
        double largura = Math.min(1280, tela.getWidth());
        double altura = Math.min(780, tela.getHeight() - BORDA_TITULO);
        stage.setScene(new Scene(raiz, largura, altura));
        stage.setTitle(EMPRESA + " | " + SUBTITULO);
        stage.setMinWidth(Math.min(960, tela.getWidth()));
        stage.setMinHeight(Math.min(600, tela.getHeight()));
        if (tela.getWidth() < 1300 || tela.getHeight() < 780 + BORDA_TITULO) {
            stage.setMaximized(true);
        } else {
            stage.centerOnScreen();
        }
        try (InputStream icone = App.class.getResourceAsStream("/images/logo.png")) {
            if (icone != null) {
                stage.getIcons().add(new Image(icone));
            }
        }
        stage.show();
        LOG.info("Sistema iniciado");
    }

    @Override
    public void stop() {
        JPAUtil.fechar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
