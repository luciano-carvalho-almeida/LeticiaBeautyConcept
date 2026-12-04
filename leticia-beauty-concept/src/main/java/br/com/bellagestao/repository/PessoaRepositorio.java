package br.com.bellagestao.repository;

import br.com.bellagestao.model.Pessoa;
import br.com.bellagestao.service.Validador;

import java.util.List;

/**
 * Consultas comuns a Cliente e Profissional (subclasses de Pessoa).
 */
public abstract class PessoaRepositorio<T extends Pessoa> extends RepositorioJpa<T> {

    protected PessoaRepositorio(Class<T> classe) {
        super(classe);
    }

    /** Pesquisa por parte do nome ou do CPF. */
    public List<T> pesquisar(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarOrdenadoPorNome();
        }
        String digitos = Validador.somenteDigitos(texto);
        return consultar(em -> em.createQuery(
                        "select p from " + getNomeEntidade() + " p "
                                + "where lower(p.nome) like :nome or p.cpf like :cpf order by p.nome", getClasse())
                .setParameter("nome", "%" + texto.trim().toLowerCase() + "%")
                .setParameter("cpf", digitos.isEmpty() ? "#" : "%" + digitos + "%")
                .getResultList());
    }

    public List<T> listarOrdenadoPorNome() {
        return consultar(em -> em.createQuery(
                "select p from " + getNomeEntidade() + " p order by p.nome", getClasse()).getResultList());
    }

    /** Verifica o CPF em toda a tabela pessoa (clientes e profissionais), ignorando o próprio registro. */
    public boolean cpfEmUso(String cpf, Long ignorarId) {
        long id = ignorarId == null ? -1L : ignorarId;
        return consultar(em -> em.createQuery(
                        "select count(p) from Pessoa p where p.cpf = :cpf and p.id <> :id", Long.class)
                .setParameter("cpf", cpf)
                .setParameter("id", id)
                .getSingleResult()) > 0;
    }

    /** Indica se há registros que dependem desta pessoa (impede exclusão). */
    public abstract boolean possuiVinculos(Long id);
}
