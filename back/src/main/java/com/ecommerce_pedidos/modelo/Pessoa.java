package com.ecommerce_pedidos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public abstract class Pessoa {

    @Column(length = 150, nullable = false)
    private String nome;
    @Column(name = "cpf", columnDefinition = "CHAR(11)", nullable = false, unique = true)
    private String documento;

    protected Pessoa() {
    }

    public Pessoa(String nome, String documento) {
        setNome(nome);
        setDocumento(documento);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório");
        }
        this.nome = nome.trim();
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new IllegalArgumentException("Documento é obrigatório");
        }
        String valor = documento.trim();
        if (!valor.matches("\\d+")) {
            throw new IllegalArgumentException("Documento deve conter apenas dígitos: " + documento);
        }
        this.documento = valor;
    }

    public abstract String getIdentificacao();
}
