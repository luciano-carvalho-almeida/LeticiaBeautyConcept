package br.com.bellagestao.repository;

import java.util.List;
import java.util.Optional;

/**
 * Contrato genérico de persistência (CRUD) implementado por todos os repositórios.
 */
public interface Repositorio<T> {

    T salvar(T entidade);

    void remover(Long id);

    Optional<T> buscarPorId(Long id);

    List<T> listarTodos();

    long contar();
}
