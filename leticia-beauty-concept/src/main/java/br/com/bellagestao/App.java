package br.com.bellagestao;

import br.com.bellagestao.config.DatabaseConfig;
import br.com.bellagestao.config.JPAUtil;
import br.com.bellagestao.controller.Alertas;
import br.com.bellagestao.repository.BancoDadosException;
import br.com.bellagestao.service.DadosIniciaisService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.file.Files;

public class App extends Application {

    private static final Logger LOG = LoggerFactory.getLogger(App.class);

    public static final String EMPRESA = "Letícia Beauty Concept";
    public static final String SUBTITULO = "Esteticista e Cosmetóloga";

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
        stage.setScene(new Scene(raiz, 1280, 780));
        stage.setTitle(EMPRESA + " | " + SUBTITULO);
        stage.setMinWidth(1100);
        stage.setMinHeight(680);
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
