package br.com.bellagestao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "servico")
public class Servico extends EntidadeBase {

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(length = 255)
    private String descricao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor = BigDecimal.ZERO;

    @Column(name = "duracao_minutos", nullable = false)
    private int duracaoMinutos = 60;

    @Column(nullable = false)
    private boolean ativo = true;

    public Servico() {
    }

    public Servico(String nome, BigDecimal valor, int duracaoMinutos) {
        this.nome = nome;
        this.valor = valor;
        this.duracaoMinutos = duracaoMinutos;
    }

    public String getStatus() {
        return ativo ? "Ativo" : "Inativo";
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return nome + " (" + duracaoMinutos + " min)";
    }
}
