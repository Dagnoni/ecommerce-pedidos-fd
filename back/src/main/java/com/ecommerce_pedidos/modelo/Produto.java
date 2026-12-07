package com.ecommerce_pedidos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(length = 50, nullable = false, unique = true, updatable = false)
    private String codigo;
    @Column(length = 150, nullable = false)
    private String nome;
    @Column(columnDefinition = "TEXT")
    private String descricao;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal preco;
    @Column(name = "quantidade_em_estoque", nullable = false)
    private Integer quantidadeEmEstoque;
    @Column(nullable = false)
    private Boolean ativo;
    @Column(length = 50)
    private String categoria;
    @Column(name = "descricao_curta", length = 150)
    private String descricaoCurta;
    // URL ou imagem em texto (data URL) enviada pelo painel
    @Column(columnDefinition = "MEDIUMTEXT")
    private String imagem;
    // listas separadas por vírgula, ex.: "Preto,Prata"
    @Column(length = 255)
    private String cores;
    @Column(length = 255)
    private String armazenamentos;

    protected Produto() {
    }

    public Produto(String codigo, String nome, BigDecimal preco,
                   Integer quantidadeEmEstoque) {

        setCodigo(codigo);
        setNome(nome);
        setPreco(preco);
        setQuantidadeEmEstoque(quantidadeEmEstoque);

        this.ativo = true;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    private void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "Código é obrigatório");
        }

        this.codigo = codigo.trim();
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "Nome é obrigatório");
        }

        this.nome = nome.trim();
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getDescricaoCurta() {
        return descricaoCurta;
    }

    public void setDescricaoCurta(String descricaoCurta) {
        this.descricaoCurta = descricaoCurta;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    public String getCores() {
        return cores;
    }

    public void setCores(String cores) {
        this.cores = cores;
    }

    public String getArmazenamentos() {
        return armazenamentos;
    }

    public void setArmazenamentos(String armazenamentos) {
        this.armazenamentos = armazenamentos;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public void setPreco(BigDecimal preco) {
        if (preco == null || preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Preço não pode ser negativo: " + preco);
        }

        this.preco = preco;
    }

    public Integer getQuantidadeEmEstoque() {
        return quantidadeEmEstoque;
    }

    public void setQuantidadeEmEstoque(Integer quantidadeEmEstoque) {
        if (quantidadeEmEstoque == null || quantidadeEmEstoque < 0) {
            throw new IllegalArgumentException(
                    "Estoque não pode ser negativo: "
                    + quantidadeEmEstoque);
        }

        this.quantidadeEmEstoque = quantidadeEmEstoque;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }

    public boolean temEstoqueDisponivel(int quantidadeDesejada) {
        return ativo && quantidadeEmEstoque >= quantidadeDesejada;
    }

    public void baixarEstoque(int quantidade)
            throws EstoqueInsuficienteException {

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "Quantidade deve ser positiva");
        }

        if (quantidade > this.quantidadeEmEstoque) {
            throw new EstoqueInsuficienteException(this, quantidade);
        }

        this.quantidadeEmEstoque -= quantidade;
    }

    @Override
    public String toString() {
        return String.format(
                "[%s] %s - R$ %s (%d em estoque)",
                this.codigo,
                this.nome,
                this.preco.toPlainString(),
                this.quantidadeEmEstoque);
    }
}
