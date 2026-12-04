package br.com.bellagestao.repository;

import br.com.bellagestao.model.Servico;

import java.util.List;

public class ServicoRepository extends RepositorioJpa<Servico> {

    public ServicoRepository() {
        super(Servico.class);
    }

    public List<Servico> pesquisar(String nome) {
        String filtro = nome == null ? "" : nome.trim().toLowerCase();
        return consultar(em -> em.createQuery(
                        "select s from Servico s where lower(s.nome) like :nome order by s.nome", Servico.class)
                .setParameter("nome", "%" + filtro + "%")
                .getResultList());
    }

    public List<Servico> listarAtivos() {
        return consultar(em -> em.createQuery(
                "select s from Servico s where s.ativo = true order by s.nome", Servico.class).getResultList());
    }

    public long contarAtivos() {
        return consultar(em -> em.createQuery(
                "select count(s) from Servico s where s.ativo = true", Long.class).getSingleResult());
    }

    public boolean possuiAgendamentos(Long id) {
        return consultar(em -> em.createQuery(
                        "select count(a) from Agendamento a where a.servico.id = :id", Long.class)
                .setParameter("id", id).getSingleResult()) > 0;
    }
}
