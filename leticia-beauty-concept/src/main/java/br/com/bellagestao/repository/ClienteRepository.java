package br.com.bellagestao.repository;

import br.com.bellagestao.model.Cliente;

public class ClienteRepository extends PessoaRepositorio<Cliente> {

    public ClienteRepository() {
        super(Cliente.class);
    }

    @Override
    public boolean possuiVinculos(Long id) {
        return consultar(em -> {
            long agendamentos = em.createQuery(
                            "select count(a) from Agendamento a where a.cliente.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            long vendas = em.createQuery("select count(v) from Venda v where v.cliente.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            return agendamentos + vendas > 0;
        });
    }
}
