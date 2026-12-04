package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.repository.ProfissionalRepository;

import java.util.List;

public class ProfissionalService extends PessoaService<Profissional> {

    private final ProfissionalRepository profissionalRepository;

    public ProfissionalService() {
        this(new ProfissionalRepository());
    }

    private ProfissionalService(ProfissionalRepository repo) {
        super(repo);
        this.profissionalRepository = repo;
    }

    public List<Profissional> listarAtivos() {
        return profissionalRepository.listarAtivos();
    }

    /** Ativa ou desativa (inativa não aparece na agenda). */
    public Profissional alternarAtivo(Profissional p) {
        Profissional atual = profissionalRepository.buscarPorId(p.getId())
                .orElseThrow(() -> new NegocioException("Profissional não encontrada. Atualize a lista."));
        atual.setAtivo(!atual.isAtivo());
        return profissionalRepository.salvar(atual);
    }

    @Override
    protected void validarEspecifico(Profissional profissional) {
        Validador.obrigatorio(profissional.getEspecialidade(), "Especialidade");
    }

    @Override
    protected String mensagemVinculos() {
        return "possui agendamentos e não pode ser excluído(a). Desmarque \"Ativo\" para inativá-lo(a).";
    }
}
