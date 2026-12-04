package br.com.bellagestao.controller;

import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * Base das janelas de diálogo (formulário de produto, ajuste de estoque,
 * alteração de preço, venda rápida): guarda se o usuário confirmou e sabe fechar a janela.
 */
public abstract class DialogoBase {

    private boolean confirmado;

    public boolean isConfirmado() {
        return confirmado;
    }

    /** Fecha a janela marcando a ação como concluída. */
    protected void confirmarEFechar(Node qualquerComponente) {
        confirmado = true;
        fechar(qualquerComponente);
    }

    protected void fechar(Node qualquerComponente) {
        ((Stage) qualquerComponente.getScene().getWindow()).close();
    }
}
