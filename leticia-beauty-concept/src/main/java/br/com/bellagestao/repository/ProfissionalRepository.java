package br.com.bellagestao.repository;

import br.com.bellagestao.model.Profissional;

import java.util.List;

public class ProfissionalRepository extends PessoaRepositorio<Profissional> {

    public ProfissionalRepository() {
        super(Profissional.class);
    }

    public List<Profissional> listarAtivos() {
        return consultar(em -> em.createQuery(
                "select p from Profissional p where p.ativo = true order by p.nome", Profissional.class)
                .getResultList());
    }

    @Override
    public boolean possuiVinculos(Long id) {
        return consultar(em -> em.createQuery(
                        "select count(a) from Agendamento a where a.profissional.id = :id", Long.class)
                .setParameter("id", id).getSingleResult()) > 0;
    }
}
