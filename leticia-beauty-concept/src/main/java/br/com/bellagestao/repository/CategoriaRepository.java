package br.com.bellagestao.repository;

import br.com.bellagestao.model.Categoria;

import java.util.List;

public class CategoriaRepository extends RepositorioJpa<Categoria> {

    public CategoriaRepository() {
        super(Categoria.class);
    }

    public List<Categoria> listarOrdenado() {
        return consultar(em -> em.createQuery("select c from Categoria c order by c.nome", Categoria.class)
                .getResultList());
    }

    public boolean nomeEmUso(String nome, Long ignorarId) {
        long id = ignorarId == null ? -1L : ignorarId;
        return consultar(em -> em.createQuery(
                        "select count(c) from Categoria c where lower(c.nome) = :nome and c.id <> :id", Long.class)
                .setParameter("nome", nome.trim().toLowerCase())
                .setParameter("id", id)
                .getSingleResult()) > 0;
    }

    public long contarProdutos(Long categoriaId) {
        return consultar(em -> em.createQuery(
                        "select count(p) from Produto p where p.categoria.id = :id", Long.class)
                .setParameter("id", categoriaId)
                .getSingleResult());
    }
}
