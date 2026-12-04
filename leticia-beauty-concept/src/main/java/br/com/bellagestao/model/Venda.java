package br.com.bellagestao.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Venda com relacionamento 1:N para ItemVenda (cascade: os itens são
 * gravados e removidos junto com a venda).
 */
@Entity
@Table(name = "venda")
public class Venda extends EntidadeBase {

    /** Opcional: venda de balcão sem cliente identificado. */
    @ManyToOne
    @JoinColumn(name = "cliente_id")
    private Cliente cliente;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora = LocalDateTime.now();

    @Enumerated(EnumType.STRING)
    @Column(name = "forma_pagamento", nullable = false, length = 20)
    private FormaPagamento formaPagamento;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal desconto = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemVenda> itens = new ArrayList<>();

    public Venda() {
    }

    // ---------- regras do domínio ----------

    /** Adiciona o produto (ou soma a quantidade, se já estiver na venda). */
    public void adicionarItem(Produto produto, int quantidade) {
        if (produto == null) {
            throw new NegocioException("Selecione um produto.");
        }
        if (quantidade <= 0) {
            throw new NegocioException("A quantidade deve ser maior que zero.");
        }
        ItemVenda existente = itens.stream()
                .filter(i -> i.getProduto().getId().equals(produto.getId()))
                .findFirst().orElse(null);
        int novaQuantidade = quantidade + (existente == null ? 0 : existente.getQuantidade());
        if (novaQuantidade > produto.getQuantidadeEstoque()) {
            throw new NegocioException("Estoque insuficiente para \"" + produto.getNome()
                    + "\". Disponível: " + produto.getQuantidadeEstoque() + ".");
        }
        if (existente == null) {
            ItemVenda item = new ItemVenda(produto, quantidade);
            item.setVenda(this);
            itens.add(item);
        } else {
            existente.setQuantidade(novaQuantidade);
        }
        recalcularTotal();
    }

    public void removerItem(ItemVenda item) {
        itens.remove(item);
        recalcularTotal();
    }

    public BigDecimal getSubtotal() {
        return itens.stream().map(ItemVenda::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void aplicarDesconto(BigDecimal valor) {
        BigDecimal d = valor == null ? BigDecimal.ZERO : valor;
        if (d.signum() < 0) {
            throw new NegocioException("O desconto não pode ser negativo.");
        }
        if (d.compareTo(getSubtotal()) > 0) {
            throw new NegocioException("O desconto não pode ser maior que o subtotal.");
        }
        this.desconto = d;
        recalcularTotal();
    }

    public void recalcularTotal() {
        BigDecimal t = getSubtotal().subtract(desconto);
        total = t.signum() < 0 ? BigDecimal.ZERO : t;
    }

    public int getQuantidadeItens() {
        return itens.stream().mapToInt(ItemVenda::getQuantidade).sum();
    }

    // ---------- getters e setters ----------

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora) {
        this.dataHora = dataHora;
    }

    public FormaPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(FormaPagamento formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public BigDecimal getDesconto() {
        return desconto;
    }

    public BigDecimal getTotal() {
        return total;
    }

    /** Lista somente leitura: alterações passam por adicionarItem/removerItem. */
    public List<ItemVenda> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
