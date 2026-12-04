package br.com.bellagestao.controller;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;

import java.util.List;
import java.util.function.Function;

/**
 * Utilitário das tabelas, usado por todas as telas "lista + ações"
 * (evita repetir o mesmo código em cada controller).
 */
public final class Tabelas {

    private Tabelas() {
    }

    /** Define o texto de uma coluna a partir de uma função. */
    public static <T> void coluna(TableColumn<T, String> coluna, Function<T, Object> valor) {
        coluna.setCellValueFactory(c -> {
            Object v = c.getValue() == null ? null : valor.apply(c.getValue());
            return new SimpleStringProperty(v == null ? "" : v.toString());
        });
    }

    /**
     * Troca os itens da tabela e força o redesenho das células.
     * Sem o refresh(), uma linha recarregada do banco com o mesmo id (equals por id)
     * é considerada "igual" pelo JavaFX e continuaria mostrando os valores antigos.
     */
    public static <T> void atualizar(TableView<T> tabela, List<T> itens) {
        tabela.setItems(FXCollections.observableArrayList(itens));
        tabela.refresh();
    }

    /** Recarrega mantendo selecionada a mesma linha (comparação por equals = mesmo id). */
    public static <T> void atualizarMantendoSelecao(TableView<T> tabela, List<T> itens) {
        T selecionado = tabela.getSelectionModel().getSelectedItem();
        atualizar(tabela, itens);
        if (selecionado != null) {
            int i = tabela.getItems().indexOf(selecionado);
            if (i >= 0) {
                tabela.getSelectionModel().select(i);
            }
        }
    }

    /** Os botões só ficam habilitados com uma linha selecionada. */
    public static void habilitarComSelecao(TableView<?> tabela, Button... botoes) {
        for (Button b : botoes) {
            b.disableProperty().bind(tabela.getSelectionModel().selectedItemProperty().isNull());
        }
    }

    /** Atalhos de teclado: Enter abre/edita, Delete exclui (qualquer um pode ser null). */
    public static void atalhos(TableView<?> tabela, Runnable aoEnter, Runnable aoDelete) {
        tabela.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER && aoEnter != null) {
                aoEnter.run();
            } else if (e.getCode() == KeyCode.DELETE && aoDelete != null) {
                aoDelete.run();
            }
        });
    }

    /** Cria um item de menu de contexto. */
    public static MenuItem item(String texto, Runnable acao) {
        MenuItem m = new MenuItem(texto);
        m.setOnAction(e -> acao.run());
        return m;
    }

    /**
     * Configura as linhas: classe CSS por item (destaque), duplo clique e menu do botão direito.
     *
     * @param classeCss    devolve a classe CSS da linha (ou null para nenhuma)
     * @param duploClique  ação do duplo clique (ou null)
     * @param menu         menu do botão direito (ou null)
     */
    public static <T> void linhas(TableView<T> tabela, Function<T, String> classeCss,
                                  Runnable duploClique, ContextMenu menu) {
        tabela.setRowFactory(tv -> {
            TableRow<T> linha = new TableRow<>() {
                private String classeAtual;

                @Override
                protected void updateItem(T item, boolean vazio) {
                    super.updateItem(item, vazio);
                    if (classeAtual != null) {
                        getStyleClass().remove(classeAtual);
                        classeAtual = null;
                    }
                    if (!vazio && item != null && classeCss != null) {
                        classeAtual = classeCss.apply(item);
                        if (classeAtual != null) {
                            getStyleClass().add(classeAtual);
                        }
                    }
                }
            };
            if (duploClique != null) {
                linha.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && !linha.isEmpty()) {
                        duploClique.run();
                    }
                });
            }
            if (menu != null) {
                linha.contextMenuProperty().bind(
                        Bindings.when(linha.emptyProperty()).then((ContextMenu) null).otherwise(menu));
            }
            return linha;
        });
    }
}
