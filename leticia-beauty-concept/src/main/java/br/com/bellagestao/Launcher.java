package br.com.bellagestao;

/**
 * Ponto de entrada para executar pelo IntelliJ (botão Run) ou pelo .jar.
 * Uma classe que NÃO estende Application evita o erro
 * "JavaFX runtime components are missing" fora do module-path.
 */
public class Launcher {

    public static void main(String[] args) {
        App.main(args);
    }
}
