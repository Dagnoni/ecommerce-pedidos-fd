package com.ecommerce_pedidos.modelo;

import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "cliente")
public class Cliente extends Pessoa {

    private static final String REGEX_EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 150, nullable = false)
    private String email;
    @Column(length = 20)
    private String telefone;
    @Column(length = 150)
    private String rua;
    @Column(length = 100)
    private String bairro;
    @Column(name = "numero_casa")
    private Integer numeroCasa;
    @Column(length = 100)
    private String cidade;
    @Column(length = 50)
    private String estado;
    @Column(name = "pais_nacao", length = 100)
    private String paisNacao;

    @Column(name = "senha_hash", length = 100)
    private String senhaHash;

    @Column(length = 20, nullable = false)
    private String perfil = "CLIENTE";

    protected Cliente() {
    }

    public Cliente(String nome, String cpf, String email, String telefone,
                   String rua, String bairro, Integer numeroCasa,
                   String cidade, String estado, String paisNacao) {

        super(nome, cpf);

        setEmail(email);
        this.telefone = telefone;
        this.rua = rua;
        this.bairro = bairro;
        this.numeroCasa = numeroCasa;
        this.cidade = cidade;
        this.estado = estado;
        this.paisNacao = paisNacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public void setDocumento(String documento) {
        if (documento == null || !documento.trim().matches("\\d{11}")) {
            throw new IllegalArgumentException(
                "Cliente deve ter CPF com 11 dígitos: " + documento
            );
        }

        super.setDocumento(documento);
    }

    @Override
    public String getIdentificacao() {
        return getNome() + " (CPF " + getDocumento() + ")";
    }

    public String getCpf() {
        return getDocumento();
    }

    public void setCpf(String cpf) {
        setDocumento(cpf);
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public String getPerfil() {
        return perfil;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank()
                || !email.trim().matches(REGEX_EMAIL)) {

            throw new IllegalArgumentException(
                "E-mail inválido."
            );
        }

        this.email = normalizarEmail(email);
    }

    public static String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public Integer getNumeroCasa() {
        return numeroCasa;
    }

    public void setNumeroCasa(Integer numeroCasa) {
        this.numeroCasa = numeroCasa;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPaisNacao() {
        return paisNacao;
    }

    public void setPaisNacao(String paisNacao) {
        this.paisNacao = paisNacao;
    }

    @Override
    public String toString() {
        return String.format("%s - %s", getIdentificacao(), email);
    }
}
