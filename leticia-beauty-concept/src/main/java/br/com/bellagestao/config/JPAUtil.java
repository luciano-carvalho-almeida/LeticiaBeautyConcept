package br.com.bellagestao.config;

import br.com.bellagestao.repository.BancoDadosException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Fábrica única (Singleton) de EntityManager para toda a aplicação.
 */
public final class JPAUtil {

    private static final Logger LOG = LoggerFactory.getLogger(JPAUtil.class);
    private static final String UNIDADE = "bellagestaoPU";
    private static EntityManagerFactory emf;

    private JPAUtil() {
    }

    public static synchronized EntityManagerFactory getFactory() {
        if (emf == null || !emf.isOpen()) {
            testarConexao(); // mensagem clara antes de iniciar o Hibernate
            try {
                emf = Persistence.createEntityManagerFactory(UNIDADE, DatabaseConfig.propriedadesJpa());
                LOG.info("Conectado ao banco: {}", DatabaseConfig.getUrl());
            } catch (RuntimeException e) {
                LOG.error("Erro ao iniciar o Hibernate/JPA", e);
                throw new BancoDadosException("Erro ao iniciar o Hibernate/JPA: " + causaRaiz(e), e);
            }
        }
        return emf;
    }

    /**
     * Abre uma conexão JDBC simples para descobrir o motivo exato de uma falha.
     */
    private static void testarConexao() {
        String url = DatabaseConfig.getUrl();
        try (Connection c = DriverManager.getConnection(url, DatabaseConfig.getUsuario(), DatabaseConfig.getSenha())) {
            // conexão OK
        } catch (SQLException e) {
            String motivo;
            if (url.startsWith("jdbc:h2:")) {
                // o H2 cria o banco sozinho; os erros típicos são permissão de pasta ou arquivo em uso
                motivo = "Não foi possível abrir o banco de dados local em:\n" + url
                        + "\n\nVerifique se a pasta " + DatabaseConfig.getPastaSistema().resolve("dados")
                        + " existe e tem permissão de escrita.";
            } else {
                String estado = e.getSQLState() == null ? "" : e.getSQLState();
                motivo = switch (estado) {
                    case "28P01", "28000" -> "Usuário ou SENHA do PostgreSQL incorretos.\n"
                            + "Corrija db.user / db.password em database.properties.";
                    case "3D000" -> "O banco de dados 'bellagestao' NÃO existe.\n"
                            + "No pgAdmin 4 crie o banco e execute os scripts da pasta sql/.";
                    case "08001", "08004", "08006" -> "O servidor PostgreSQL não respondeu em " + url + ".\n"
                            + "Verifique se o serviço do PostgreSQL está iniciado.";
                    default -> e.getMessage();
                };
            }
            LOG.error("Falha ao conectar em {}", url, e);
            throw new BancoDadosException("Não foi possível conectar ao banco de dados.\n\n" + motivo
                    + "\n\nDetalhe técnico: " + e.getMessage(), e);
        }
    }

    public static EntityManager getEntityManager() {
        return getFactory().createEntityManager();
    }

    public static synchronized void fechar() {
        if (emf != null && emf.isOpen()) {
            emf.close();
            LOG.info("Conexão com o banco encerrada");
        }
    }

    private static String causaRaiz(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }
}
