package br.com.bellagestao.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.nio.file.Path;

/**
 * Abre um arquivo (ex.: PDF) no programa padrão do sistema operacional.
 */
public final class Arquivos {

    private static final Logger LOG = LoggerFactory.getLogger(Arquivos.class);

    private Arquivos() {
    }

    public static void abrir(Path arquivo) {
        // roda fora da thread do JavaFX para não travar a tela
        Thread t = new Thread(() -> {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(arquivo.toFile());
                }
            } catch (Exception e) {
                LOG.warn("Não foi possível abrir {}", arquivo, e);
            }
        });
        t.setDaemon(true);
        t.start();
    }
}
