package br.com.bellagestao.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.DiscriminatorValue;

@Entity
@DiscriminatorValue("PROFISSIONAL")
public class Profissional extends Pessoa {

    @Column(length = 80)
    private String especialidade;

    /** Coluna sem NOT NULL: na tabela única ela fica vazia nas linhas de clientes. */
    @Column
    private boolean ativo = true;

    public Profissional() {
    }

    public Profissional(String nome, String cpf, String telefone, String email, String especialidade) {
        super(nome, cpf, telefone, email);
        this.especialidade = especialidade;
    }

    @Override
    public String getTipo() {
        return "Profissional";
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
}
