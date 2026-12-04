package br.com.bellagestao.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Lê as configurações de banco de dados.
 * Ordem: database.properties do classpath e, se existir, database.properties
 * na pasta onde o sistema é executado (sobrescreve o primeiro).
 *
 * Padrão: H2 embarcado (arquivo na pasta do usuário). PostgreSQL é opcional.
 */
public final class DatabaseConfig {

    private static final Logger LOG = LoggerFactory.getLogger(DatabaseConfig.class);
    private static final String ARQUIVO = "database.properties";
    private static final Properties PROPS = carregar();

    private DatabaseConfig() {
    }

    private static Properties carregar() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/" + ARQUIVO)) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            LOG.warn("Não foi possível ler o {} interno", ARQUIVO, e);
        }
        Path externo = Path.of(ARQUIVO);
        if (Files.exists(externo)) {
            try (Reader r = Files.newBufferedReader(externo, StandardCharsets.UTF_8)) {
                p.load(r);
                LOG.info("Usando configuração externa: {}", externo.toAbsolutePath());
            } catch (IOException e) {
                LOG.warn("Não foi possível ler {}", externo.toAbsolutePath(), e);
            }
        }
        return p;
    }

    /** Troca ${user.home} pela pasta do usuário (Properties não faz isso sozinho). */
    private static String expandir(String valor) {
        String home = System.getProperty("user.home").replace('\\', '/');
        return valor.replace("${user.home}", home);
    }

    public static String getUrl() {
        return expandir(PROPS.getProperty("db.url",
                "jdbc:h2:file:${user.home}/.bellagestao/dados/bellagestao;AUTO_SERVER=TRUE"));
    }

    public static String getUsuario() {
        return PROPS.getProperty("db.user", "sa");
    }

    public static String getSenha() {
        return PROPS.getProperty("db.password", "");
    }

    public static String getDriver() {
        return PROPS.getProperty("db.driver", "org.h2.Driver");
    }

    public static String getDialect() {
        return PROPS.getProperty("db.dialect", "org.hibernate.dialect.H2Dialect");
    }

    public static String getDdlAuto() {
        return PROPS.getProperty("db.ddl", "update");
    }

    public static String getCaminhoPgDump() {
        return PROPS.getProperty("backup.pgdump", "pg_dump");
    }

    public static boolean isH2() {
        return getUrl().startsWith("jdbc:h2:");
    }

    /** Pasta base do sistema na máquina do usuário: ~/.bellagestao */
    public static Path getPastaSistema() {
        return Path.of(System.getProperty("user.home"), ".bellagestao");
    }

    /** Propriedades que completam o persistence.xml em tempo de execução. */
    public static Map<String, Object> propriedadesJpa() {
        Map<String, Object> m = new HashMap<>();
        m.put("jakarta.persistence.jdbc.driver", getDriver());
        m.put("jakarta.persistence.jdbc.url", getUrl());
        m.put("jakarta.persistence.jdbc.user", getUsuario());
        m.put("jakarta.persistence.jdbc.password", getSenha());
        m.put("hibernate.dialect", getDialect());
        m.put("hibernate.hbm2ddl.auto", getDdlAuto());
        return m;
    }
}
