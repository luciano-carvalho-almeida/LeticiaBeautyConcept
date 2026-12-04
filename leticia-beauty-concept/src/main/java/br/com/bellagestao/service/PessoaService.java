package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Pessoa;
import br.com.bellagestao.repository.PessoaRepositorio;

import java.util.List;

/**
 * Regras comuns a clientes e profissionais. Usa o padrão Template Method:
 * salvar() faz as validações gerais e chama validarEspecifico(), que cada
 * subclasse implementa (polimorfismo).
 */
public abstract class PessoaService<T extends Pessoa> {

    protected final PessoaRepositorio<T> repositorio;

    protected PessoaService(PessoaRepositorio<T> repositorio) {
        this.repositorio = repositorio;
    }

    public List<T> listar() {
        return repositorio.listarOrdenadoPorNome();
    }

    public List<T> pesquisar(String texto) {
        return repositorio.pesquisar(texto);
    }

    public T salvar(T pessoa) {
        Validador.obrigatorio(pessoa.getNome(), "Nome");
        pessoa.setNome(pessoa.getNome().trim());

        String cpf = Validador.somenteDigitos(pessoa.getCpf());
        Validador.cpf(cpf);
        pessoa.setCpf(cpf);
        if (repositorio.cpfEmUso(cpf, pessoa.getId())) {
            throw new NegocioException("Este CPF já está cadastrado (cliente ou profissional).");
        }

        Validador.email(pessoa.getEmail());
        validarEspecifico(pessoa);
        return repositorio.salvar(pessoa);
    }

    public void excluir(T pessoa) {
        if (pessoa == null || pessoa.isNova()) {
            throw new NegocioException("Selecione um registro na tabela.");
        }
        if (repositorio.possuiVinculos(pessoa.getId())) {
            // getTipo() é polimórfico: "Cliente" ou "Profissional"
            throw new NegocioException(pessoa.getTipo() + " \"" + pessoa.getNome() + "\": " + mensagemVinculos());
        }
        repositorio.remover(pessoa.getId());
    }

    protected abstract void validarEspecifico(T pessoa);

    protected abstract String mensagemVinculos();
}
