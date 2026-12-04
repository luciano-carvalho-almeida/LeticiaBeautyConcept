package br.com.bellagestao.service;

import br.com.bellagestao.model.Categoria;
import br.com.bellagestao.model.Profissional;
import br.com.bellagestao.model.Servico;
import br.com.bellagestao.repository.CategoriaRepository;
import br.com.bellagestao.repository.ProfissionalRepository;
import br.com.bellagestao.repository.ServicoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

/**
 * Cadastra os dados básicos na primeira execução (banco vazio):
 * categorias de produtos, serviços comuns e a profissional Letícia.
 * Com o H2 não há pgAdmin para rodar scripts, então o próprio sistema faz isso.
 */
public class DadosIniciaisService {

    private static final Logger LOG = LoggerFactory.getLogger(DadosIniciaisService.class);

    private final CategoriaRepository categoriaRepository = new CategoriaRepository();
    private final ServicoRepository servicoRepository = new ServicoRepository();
    private final ProfissionalRepository profissionalRepository = new ProfissionalRepository();

    public void carregarSeVazio() {
        if (categoriaRepository.contar() == 0) {
            for (String nome : new String[]{"Cremes", "Hidratantes", "Protetores solares", "Séruns",
                    "Limpeza facial", "Máscaras faciais", "Maquiagem", "Cosméticos em geral"}) {
                categoriaRepository.salvar(new Categoria(nome));
            }
            LOG.info("Categorias iniciais cadastradas");
        }
        if (servicoRepository.contar() == 0) {
            servicoRepository.salvar(servico("Limpeza de pele", "Limpeza profunda com extração e máscara calmante", "150.00", 90));
            servicoRepository.salvar(servico("Design de sobrancelhas", "Design com pinça e linha", "45.00", 30));
            servicoRepository.salvar(servico("Hidratação facial", "Hidratação com ativos e massagem facial", "120.00", 60));
            servicoRepository.salvar(servico("Massagem relaxante", "Massagem corporal com óleos essenciais", "130.00", 60));
            servicoRepository.salvar(servico("Depilação", "Depilação com cera (por região)", "60.00", 30));
            LOG.info("Serviços iniciais cadastrados");
        }
        if (profissionalRepository.contar() == 0) {
            // CPF provisório (válido): trocar pelos dados reais em Agendamentos > Profissionais
            profissionalRepository.salvar(new Profissional("Letícia", "00000000191", "", "", "Esteticista e Cosmetóloga"));
            LOG.info("Profissional inicial cadastrada");
        }
    }

    private static Servico servico(String nome, String descricao, String valor, int minutos) {
        Servico s = new Servico(nome, new BigDecimal(valor), minutos);
        s.setDescricao(descricao);
        return s;
    }
}
