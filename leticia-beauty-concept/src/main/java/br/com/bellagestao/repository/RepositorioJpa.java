package br.com.bellagestao.repository;

import br.com.bellagestao.config.JPAUtil;
import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.EntidadeBase;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implementação base com JPA. Cada operação abre e fecha o seu EntityManager;
 * as subclasses só escrevem as consultas específicas.
 */
public abstract class RepositorioJpa<T extends EntidadeBase> implements Repositorio<T> {

    private static final Logger LOG = LoggerFactory.getLogger(RepositorioJpa.class);

    private final Class<T> classe;

    protected RepositorioJpa(Class<T> classe) {
        this.classe = classe;
    }

    protected Class<T> getClasse() {
        return classe;
    }

    protected String getNomeEntidade() {
        return classe.getSimpleName();
    }

    @Override
    public T salvar(T entidade) {
        return emTransacao(em -> em.merge(entidade));
    }

    @Override
    public void remover(Long id) {
        emTransacao(em -> {
            T entidade = em.find(classe, id);
            if (entidade != null) {
                em.remove(entidade);
            }
            return null;
        });
    }

    @Override
    public Optional<T> buscarPorId(Long id) {
        return consultar(em -> Optional.ofNullable(em.find(classe, id)));
    }

    @Override
    public List<T> listarTodos() {
        return consultar(em -> em.createQuery(
                "select e from " + getNomeEntidade() + " e order by e.id", classe).getResultList());
    }

    @Override
    public long contar() {
        return consultar(em -> em.createQuery(
                "select count(e) from " + getNomeEntidade() + " e", Long.class).getSingleResult());
    }

    // ---------- infraestrutura ----------

    /** Executa uma consulta somente leitura. */
    protected <R> R consultar(Function<EntityManager, R> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return acao.apply(em);
        } catch (PersistenceException e) {
            LOG.error("Erro em consulta", e);
            throw new BancoDadosException("Erro ao consultar o banco de dados: " + causaRaiz(e), e);
        } finally {
            em.close();
        }
    }

    /** Executa a ação dentro de uma transação, com rollback em caso de erro. */
    protected <R> R emTransacao(Function<EntityManager, R> acao) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = acao.apply(em);
            tx.commit();
            return resultado;
        } catch (NegocioException e) {
            rollback(tx);
            throw e;
        } catch (RuntimeException e) {
            rollback(tx);
            LOG.error("Erro em transação", e);
            throw new BancoDadosException("Não foi possível gravar os dados: " + causaRaiz(e), e);
        } finally {
            em.close();
        }
    }

    private static void rollback(EntityTransaction tx) {
        if (tx.isActive()) {
            tx.rollback();
        }
    }

    private static String causaRaiz(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    protected static BigDecimal paraDecimal(Object valor) {
        if (valor == null) {
            return BigDecimal.ZERO;
        }
        return valor instanceof BigDecimal b ? b : new BigDecimal(valor.toString());
    }
}
