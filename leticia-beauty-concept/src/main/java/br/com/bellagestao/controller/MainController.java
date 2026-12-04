package br.com.bellagestao.controller;

import br.com.bellagestao.util.Formatador;
import br.com.bellagestao.config.JPAUtil;
import br.com.bellagestao.service.BackupService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Janela principal: menu lateral e navegação entre as telas.
 * Cada tela é um FXML próprio carregado dentro de "areaConteudo".
 */
public class MainController {

    private static final Logger LOG = LoggerFactory.getLogger(MainController.class);
    private final BackupService backupService = new BackupService();

    @FXML private StackPane areaConteudo;
    @FXML private Label lblTitulo;
    @FXML private Label lblSubtitulo;
    @FXML private Label lblData;

    @FXML private Button btnDashboard;
    @FXML private Button btnClientes;
    @FXML private Button btnProdutos;
    @FXML private Button btnServicos;
    @FXML private Button btnAgendamentos;
    @FXML private Button btnVendas;
    @FXML private Button btnRelatorios;


    @FXML
    private void initialize() {
        lblData.setText(LocalDate.now().format(
                DateTimeFormatter.ofPattern("EEEE, dd 'de' MMMM 'de' yyyy", Formatador.PT_BR)));
        abrirDashboard();
    }

    @FXML
    private void abrirDashboard() {
        abrir("dashboard.fxml", "Dashboard", "Resumo de clientes, produtos e agendamentos", btnDashboard);
    }

    @FXML
    private void abrirClientes() {
        abrir("clientes.fxml", "Clientes", "Cadastrar, editar, excluir e pesquisar clientes", btnClientes);
    }

    @FXML
    private void abrirProdutos() {
        abrir("produtos.fxml", "Produtos", "Cosméticos, categorias, preços e estoque", btnProdutos);
    }

    @FXML
    private void abrirServicos() {
        abrir("servicos.fxml", "Serviços", "Procedimentos estéticos e seus valores", btnServicos);
    }

    @FXML
    private void abrirAgendamentos() {
        abrir("agendamentos.fxml", "Agendamentos", "Marcar, consultar e cancelar horários", btnAgendamentos);
    }

    @FXML
    private void abrirVendas() {
        abrir("vendas.fxml", "Vendas", "Registrar vendas com baixa automática do estoque", btnVendas);
    }

    @FXML
    private void abrirRelatorios() {
        abrir("relatorio-vendas.fxml", "Relatório de vendas", "Faturamento, formas de pagamento, produtos e clientes", btnRelatorios);
    }

    private void abrir(String fxml, String titulo, String subtitulo, Button botao) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource("/view/" + fxml));
            areaConteudo.getChildren().setAll(tela);
            lblTitulo.setText(titulo);
            lblSubtitulo.setText(subtitulo);
            marcarAtivo(botao);
        } catch (Exception e) {
            Throwable causa = e.getCause() != null ? e.getCause() : e;
            Alertas.erro(causa instanceof Exception ex ? ex : e);
        }
    }

    /** Destaca no menu o botão da tela aberta (classe CSS "ativo"). */
    private void marcarAtivo(Button ativo) {
        for (Button b : List.of(btnDashboard, btnClientes, btnProdutos, btnServicos, btnAgendamentos, btnVendas, btnRelatorios)) {
            b.getStyleClass().remove("ativo");
        }
        ativo.getStyleClass().add("ativo");
    }

    @FXML
    private void fazerBackup() {
        try {
            Path arquivo = backupService.fazerBackup();
            Alertas.sucesso("Backup criado em:\n" + arquivo.toAbsolutePath());
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void restaurarBackup() {
        FileChooser escolha = new FileChooser();
        escolha.setTitle("Escolha o backup para restaurar");
        if (Files.isDirectory(backupService.getPastaBackups())) {
            escolha.setInitialDirectory(backupService.getPastaBackups().toFile());
        }
        escolha.getExtensionFilters().add(new FileChooser.ExtensionFilter("Backup (*.zip)", "*.zip"));
        File arquivo = escolha.showOpenDialog(areaConteudo.getScene().getWindow());
        if (arquivo == null) {
            return;
        }
        if (!Alertas.confirmar("Os dados atuais serão substituídos pelos do backup \"" + arquivo.getName()
                + "\".\nAntes disso, uma cópia dos dados atuais será guardada. Continuar?")) {
            return;
        }
        try {
            backupService.restaurar(arquivo.toPath());
            Alertas.sucesso("Backup restaurado com sucesso.");
            abrirDashboard();
        } catch (Exception e) {
            Alertas.erro(e);
        }
    }

    @FXML
    private void sair() {
        if (Alertas.confirmar("Deseja realmente sair do sistema?")) {
            try {
                JPAUtil.fechar();
            } catch (Exception e) {
                LOG.warn("Erro ao fechar a conexão com o banco", e);
            }
            Platform.exit();
        }
    }
}
