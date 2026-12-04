package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.repository.CategoriaRepository;

import java.util.List;

public class CategoriaService {

    private final CategoriaRepository repositorio = new CategoriaRepository();

    public List<Categoria> listar() {
        return repositorio.listarOrdenado();
    }

    public Categoria salvar(Categoria c) {
        Validador.obrigatorio(c.getNome(), "Nome da categoria");
        c.setNome(c.getNome().trim());
        if (repositorio.nomeEmUso(c.getNome(), c.getId())) {
            throw new NegocioException("Já existe uma categoria com este nome.");
        }
        return repositorio.salvar(c);
    }

    public void excluir(Categoria c) {
        if (c == null || c.isNova()) {
            throw new NegocioException("Selecione uma categoria.");
        }
        long qtd = repositorio.contarProdutos(c.getId());
        if (qtd > 0) {
            throw new NegocioException("A categoria possui " + qtd + " produto(s) e não pode ser excluída.");
        }
        repositorio.remover(c.getId());
    }
}
