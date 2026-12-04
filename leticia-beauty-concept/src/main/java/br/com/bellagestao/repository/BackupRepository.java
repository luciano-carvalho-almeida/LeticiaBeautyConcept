package br.com.bellagestao.repository;

import br.com.bellagestao.config.JPAUtil;
import org.h2.tools.Restore;

import java.nio.file.Path;

/**
 * Operações de cópia de segurança do banco H2 (camada de persistência).
 */
public class BackupRepository {

    /** Comando nativo do H2: gera um .zip consistente mesmo com o sistema aberto. */
    public void gerarBackupH2(Path arquivoZip) {
        String caminho = arquivoZip.toAbsolutePath().toString().replace('\\', '/').replace("'", "''");
        var em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.createNativeQuery("BACKUP TO '" + caminho + "'").executeUpdate();
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new BancoDadosException("Não foi possível gerar o backup: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }

    /**
     * Restaura um backup do H2: fecha o banco, extrai o .zip por cima dos
     * arquivos atuais e reabre a conexão.
     */
    public void restaurarBackupH2(Path arquivoZip, Path pastaDados, String nomeBanco) {
        JPAUtil.fechar();
        try {
            Restore.execute(arquivoZip.toAbsolutePath().toString(), pastaDados.toString(), nomeBanco);
        } catch (RuntimeException e) {
            throw new BancoDadosException("Não foi possível restaurar o backup: " + e.getMessage(), e);
        } finally {
            JPAUtil.getFactory(); // reabre o banco (restaurado ou não)
        }
    }
}
