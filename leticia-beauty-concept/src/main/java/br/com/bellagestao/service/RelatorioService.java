package br.com.bellagestao.service;

import br.com.bellagestao.model.NegocioException;
import br.com.bellagestao.model.Produto;
import br.com.bellagestao.model.StatusAgendamento;
import br.com.bellagestao.model.Venda;
import br.com.bellagestao.util.Formatador;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Color;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Relatórios em PDF para a parceira, gerados a partir de consultas JPQL:
 * - Agenda do dia (AgendamentoRepository.listar)
 * - Vendas do período (VendaService.resumo: totais, por pagamento, por dia,
 *   produtos mais vendidos e melhores clientes)
 * - Produtos em alerta (ProdutoRepository.listarProximosDoVencimento,
 *   listarVencidos e listarEstoqueBaixo)
 */
public class RelatorioService {

    private static final Logger LOG = LoggerFactory.getLogger(RelatorioService.class);
    private static final String EMPRESA = "Letícia Beauty Concept";
    private static final DateTimeFormatter ARQUIVO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Color ROSA = new Color(0xB5, 0x66, 0x7A);
    private static final Color CINZA = new Color(0x88, 0x88, 0x88);
    private static final Color FUNDO_CABECALHO = new Color(0xF2, 0xE4, 0xE8);

    private static final Font TITULO = new Font(Font.HELVETICA, 16, Font.BOLD, ROSA);
    private static final Font SECAO = new Font(Font.HELVETICA, 12, Font.BOLD);
    private static final Font CABECALHO = new Font(Font.HELVETICA, 10, Font.BOLD);
    private static final Font CORPO = new Font(Font.HELVETICA, 9, Font.NORMAL);
    private static final Font RODAPE = new Font(Font.HELVETICA, 8, Font.ITALIC, CINZA);

    private final AgendamentoService agendamentoService = new AgendamentoService();
    private final ProdutoService produtoService = new ProdutoService();
    private final VendaService vendaService = new VendaService();

    /** Agenda do dia separada por profissional (cancelados ficam de fora). */
    public Path gerarAgendaDoDia(LocalDate dia) {
        if (dia == null) {
            throw new NegocioException("Escolha a data da agenda.");
        }
        List<Agendamento> lista = new ArrayList<>();
        for (Agendamento a : agendamentoService.listar(dia, dia, null)) {
            if (a.getStatus() != StatusAgendamento.CANCELADO) {
                lista.add(a);
            }
        }
        Map<String, List<Agendamento>> porProfissional = new LinkedHashMap<>();
        for (Agendamento a : lista) {
            porProfissional.computeIfAbsent(a.getProfissional().getNome(), k -> new ArrayList<>()).add(a);
        }

        Path arquivo = pastaSaida().resolve("agenda-" + dia.format(ARQUIVO) + ".pdf");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (OutputStream saida = new FileOutputStream(arquivo.toFile())) {
            PdfWriter.getInstance(doc, saida);
            doc.open();
            doc.add(new Paragraph(EMPRESA + " - Agenda do dia " + Formatador.data(dia), TITULO));

            BigDecimal totalValor = BigDecimal.ZERO;
            if (lista.isEmpty()) {
                doc.add(espacado(new Paragraph("Nenhum atendimento marcado para este dia.", CORPO)));
            }
            for (Map.Entry<String, List<Agendamento>> grupo : porProfissional.entrySet()) {
                doc.add(espacado(new Paragraph("Profissional: " + grupo.getKey(), SECAO)));
                PdfPTable tabela = tabela(new float[]{1.2f, 3, 3, 1.3f, 1.5f, 3},
                        "Hora", "Cliente", "Serviço", "Duração", "Valor", "Observação");
                for (Agendamento a : grupo.getValue()) {
                    celula(tabela, Formatador.HORA.format(a.getDataHora()));
                    celula(tabela, a.getCliente().getNome());
                    celula(tabela, a.getServico().getNome());
                    celula(tabela, a.getServico().getDuracaoMinutos() + " min");
                    celula(tabela, Formatador.moeda(a.getServico().getValor()));
                    celula(tabela, a.getObservacao());
                    totalValor = totalValor.add(a.getServico().getValor());
                }
                doc.add(tabela);
            }
            doc.add(espacado(new Paragraph("Total de atendimentos: " + lista.size()
                    + "     Total estimado: " + Formatador.moeda(totalValor), SECAO)));
            doc.add(rodape());
            doc.close();
        } catch (Exception e) {
            LOG.error("Erro ao gerar agenda em PDF", e);
            throw new NegocioException("Não foi possível gerar o PDF da agenda: " + e.getMessage());
        }
        LOG.info("Relatório gerado: {}", arquivo);
        return arquivo;
    }

    /** Produtos a vencer (30 dias), vencidos e com estoque baixo. */
    public Path gerarProdutosAlerta() {
        List<Produto> aVencer = produtoService.listarProximosDoVencimento();
        List<Produto> vencidos = produtoService.listarVencidos();
        List<Produto> estoqueBaixo = produtoService.listarEstoqueBaixo();
        LocalDate hoje = LocalDate.now();

        Path arquivo = pastaSaida().resolve("produtos-alerta-" + hoje.format(ARQUIVO) + ".pdf");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (OutputStream saida = new FileOutputStream(arquivo.toFile())) {
            PdfWriter.getInstance(doc, saida);
            doc.open();
            doc.add(new Paragraph(EMPRESA + " - Produtos em alerta", TITULO));
            doc.add(new Paragraph("Situação em " + Formatador.data(hoje), CORPO));

            doc.add(espacado(new Paragraph("Produtos a vencer nos próximos "
                    + ProdutoService.DIAS_ALERTA_VENCIMENTO + " dias", SECAO)));
            if (aVencer.isEmpty()) {
                doc.add(new Paragraph("Nenhum produto.", CORPO));
            } else {
                PdfPTable t = tabela(new float[]{3, 2, 2, 1, 1.5f, 1.5f},
                        "Produto", "Marca", "Categoria", "Qtd", "Validade", "Dias restantes");
                for (Produto p : aVencer) {
                    celula(t, p.getNome());
                    celula(t, p.getMarca());
                    celula(t, p.getCategoria().getNome());
                    celula(t, String.valueOf(p.getQuantidadeEstoque()));
                    celula(t, Formatador.data(p.getDataValidade()));
                    celula(t, String.valueOf(ChronoUnit.DAYS.between(hoje, p.getDataValidade())));
                }
                doc.add(t);
            }

            doc.add(espacado(new Paragraph("Produtos vencidos (retirar de uso)", SECAO)));
            if (vencidos.isEmpty()) {
                doc.add(new Paragraph("Nenhum produto.", CORPO));
            } else {
                PdfPTable t = tabela(new float[]{3, 2, 2, 1, 1.5f},
                        "Produto", "Marca", "Categoria", "Qtd", "Venceu em");
                for (Produto p : vencidos) {
                    celula(t, p.getNome());
                    celula(t, p.getMarca());
                    celula(t, p.getCategoria().getNome());
                    celula(t, String.valueOf(p.getQuantidadeEstoque()));
                    celula(t, Formatador.data(p.getDataValidade()));
                }
                doc.add(t);
            }

            doc.add(espacado(new Paragraph("Produtos com estoque baixo", SECAO)));
            if (estoqueBaixo.isEmpty()) {
                doc.add(new Paragraph("Nenhum produto.", CORPO));
            } else {
                PdfPTable t = tabela(new float[]{3, 2, 2, 1.2f, 1.2f, 1.2f},
                        "Produto", "Marca", "Categoria", "Atual", "Mínimo", "A repor");
                for (Produto p : estoqueBaixo) {
                    celula(t, p.getNome());
                    celula(t, p.getMarca());
                    celula(t, p.getCategoria().getNome());
                    celula(t, String.valueOf(p.getQuantidadeEstoque()));
                    celula(t, String.valueOf(p.getEstoqueMinimo()));
                    celula(t, String.valueOf(Math.max(p.getEstoqueMinimo() - p.getQuantidadeEstoque(), 0)));
                }
                doc.add(t);
            }
            doc.add(rodape());
            doc.close();
        } catch (Exception e) {
            LOG.error("Erro ao gerar relatório de produtos em PDF", e);
            throw new NegocioException("Não foi possível gerar o PDF de produtos: " + e.getMessage());
        }
        LOG.info("Relatório gerado: {}", arquivo);
        return arquivo;
    }

    /**
     * Relatório de vendas do período: indicadores, formas de pagamento, vendas por dia,
     * produtos mais vendidos, melhores clientes e a lista de vendas.
     */
    public Path gerarVendas(LocalDate inicio, LocalDate fim) {
        ResumoVendas r = vendaService.resumo(inicio, fim);
        List<Venda> vendas = vendaService.listarPorPeriodo(inicio, fim);

        Path arquivo = pastaSaida().resolve("vendas-" + inicio.format(ARQUIVO) + "-a-" + fim.format(ARQUIVO) + ".pdf");
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        try (OutputStream saida = new FileOutputStream(arquivo.toFile())) {
            PdfWriter.getInstance(doc, saida);
            doc.open();
            doc.add(new Paragraph(EMPRESA + " - Relatório de vendas", TITULO));
            doc.add(new Paragraph("Período: " + Formatador.data(inicio) + " a " + Formatador.data(fim), CORPO));

            doc.add(espacado(new Paragraph("Resumo", SECAO)));
            PdfPTable k = tabela(new float[]{1, 1, 1, 1, 1},
                    "Faturamento", "Vendas", "Ticket médio", "Itens vendidos", "Descontos");
            celula(k, Formatador.moeda(r.faturamento()));
            celula(k, String.valueOf(r.quantidadeVendas()));
            celula(k, Formatador.moeda(r.ticketMedio()));
            celula(k, String.valueOf(r.itensVendidos()));
            celula(k, Formatador.moeda(r.descontos()));
            doc.add(k);

            secaoAgrupada(doc, r, "Por forma de pagamento", "Forma de pagamento", "Vendas", r.porPagamento());
            secaoAgrupada(doc, r, "Vendas por dia", "Dia", "Vendas", r.porDia());
            secaoAgrupada(doc, r, "Produtos mais vendidos", "Produto", "Quantidade", r.maisVendidos());
            secaoAgrupada(doc, r, "Melhores clientes", "Cliente", "Compras", r.melhoresClientes());

            doc.add(espacado(new Paragraph("Vendas realizadas", SECAO)));
            if (vendas.isEmpty()) {
                doc.add(new Paragraph("Nenhuma venda no período.", CORPO));
            } else {
                PdfPTable t = tabela(new float[]{0.8f, 2.2f, 3, 2, 1, 1.5f, 1.6f},
                        "Nº", "Data", "Cliente", "Pagamento", "Itens", "Desconto", "Total");
                for (Venda v : vendas) {
                    celula(t, String.valueOf(v.getId()));
                    celula(t, Formatador.dataHora(v.getDataHora()));
                    celula(t, v.getCliente() == null ? "Balcão" : v.getCliente().getNome());
                    celula(t, v.getFormaPagamento().toString());
                    celula(t, String.valueOf(v.getQuantidadeItens()));
                    celula(t, Formatador.moeda(v.getDesconto()));
                    celula(t, Formatador.moeda(v.getTotal()));
                }
                doc.add(t);
            }
            doc.add(rodape());
            doc.close();
        } catch (Exception e) {
            LOG.error("Erro ao gerar relatório de vendas em PDF", e);
            throw new NegocioException("Não foi possível gerar o PDF de vendas: " + e.getMessage());
        }
        LOG.info("Relatório gerado: {}", arquivo);
        return arquivo;
    }

    /** Seção com tabela "descrição | quantidade | valor | %". */
    private void secaoAgrupada(Document doc, ResumoVendas r, String titulo, String colDescricao, String colQuantidade,
                               List<ResumoVendas.Linha> linhas) throws Exception {
        doc.add(espacado(new Paragraph(titulo, SECAO)));
        if (linhas.isEmpty()) {
            doc.add(new Paragraph("Sem dados no período.", CORPO));
            return;
        }
        PdfPTable t = tabela(new float[]{4, 1.4f, 1.8f, 1}, colDescricao, colQuantidade, "Valor", "%");
        for (ResumoVendas.Linha l : linhas) {
            celula(t, l.descricao());
            celula(t, String.valueOf(l.quantidade()));
            celula(t, Formatador.moeda(l.valor()));
            celula(t, r.percentual(l.valor()) + "%");
        }
        doc.add(t);
    }

    // ---------- auxiliares ----------

    /** Pasta de saída: <pasta do usuário>/Documents/bellagestao-relatorios */
    public Path pastaSaida() {
        Path pasta = Path.of(System.getProperty("user.home"), "Documents", "bellagestao-relatorios");
        try {
            Files.createDirectories(pasta);
        } catch (Exception e) {
            throw new NegocioException("Não foi possível criar a pasta de relatórios: " + pasta);
        }
        return pasta;
    }

    private static PdfPTable tabela(float[] larguras, String... cabecalhos) {
        PdfPTable t = new PdfPTable(larguras);
        t.setWidthPercentage(100);
        t.setSpacingBefore(4);
        for (String c : cabecalhos) {
            PdfPCell cel = new PdfPCell(new Phrase(c, CABECALHO));
            cel.setBackgroundColor(FUNDO_CABECALHO);
            cel.setPadding(4);
            t.addCell(cel);
        }
        t.setHeaderRows(1);
        return t;
    }

    private static void celula(PdfPTable t, String texto) {
        PdfPCell cel = new PdfPCell(new Phrase(texto == null ? "" : texto, CORPO));
        cel.setPadding(4);
        t.addCell(cel);
    }

    private static Paragraph espacado(Paragraph p) {
        p.setSpacingBefore(12);
        p.setSpacingAfter(4);
        return p;
    }

    private static Paragraph rodape() {
        Paragraph p = new Paragraph("Gerado em " + Formatador.dataHora(LocalDateTime.now())
                + " - " + EMPRESA, RODAPE);
        p.setSpacingBefore(20);
        p.setAlignment(Element.ALIGN_RIGHT);
        return p;
    }
}
