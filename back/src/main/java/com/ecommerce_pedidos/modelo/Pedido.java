package com.ecommerce_pedidos.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.ecommerce_pedidos.utils.PedidosUtils;
import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;

@Entity
@Table(name = "pedido")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 50, nullable = false, unique = true, updatable = false)
    private String numero;
    @Column(nullable = false, updatable = false)
    private LocalDate data;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false, updatable = false)
    private Cliente cliente;
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemPedido> itens = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 30, nullable = false)
    private SituacaoDoPedido situacao = SituacaoDoPedido.ABERTO;
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal frete = BigDecimal.ZERO;

    @Transient
    private ProcessadorPagamento formaPagamento;
    @Column(name = "descricao_pagamento", length = 150)
    private String descricaoPagamento;
    @Column(columnDefinition = "TEXT")
    private String comprovante;

    protected Pedido() {
    }

    public Pedido(Cliente cliente) {
        this(PedidosUtils.gerarNumeroDoPedido(), cliente);
    }

    public Pedido(String numero, Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Pedido exige um cliente");
        }

        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "Número do pedido é obrigatório");
        }

        this.numero = numero.trim();
        this.cliente = cliente;
        this.data = LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDate getData() {
        return data;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public SituacaoDoPedido getSituacao() {
        return situacao;
    }

    public ProcessadorPagamento getFormaPagamento() {
        return formaPagamento;
    }

    public String getDescricaoPagamento() {
        return descricaoPagamento;
    }

    public String getComprovante() {
        return comprovante;
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }

    public void adicionarItem(Produto produto, int quantidade)
            throws EstoqueInsuficienteException {

        if (situacao != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException(
                    "Não é possível alterar um pedido que não está aberto");
        }

        if (produto == null) {
            throw new IllegalArgumentException(
                    "Produto é obrigatório");
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero");
        }

        if (!produto.isAtivo()) {
            throw new IllegalStateException(
                    "Produto inativo: " + produto.getNome());
        }

        if (!produto.temEstoqueDisponivel(quantidade)) {
            throw new EstoqueInsuficienteException(
                    produto, quantidade);
        }

        for (ItemPedido item : itens) {

            if (item.getProduto().getCodigo()
                    .equals(produto.getCodigo())) {

                throw new IllegalStateException(
                        "Produto já está no pedido: "
                        + produto.getNome());
            }
        }

        incluirItem(new ItemPedido(produto, quantidade, produto.getPreco()));
    }

    public void adicionarItem(Produto produto)
            throws EstoqueInsuficienteException {

        adicionarItem(produto, 1);
    }

    public void incluirItem(ItemPedido item) {
        if (situacao != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem receber itens.");
        }
        item.vincularAo(this);
        itens.add(item);
    }

    public void removerItem(ItemPedido item) {
        if (situacao != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem perder itens.");
        }
        itens.remove(item);
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public void aplicarFrete(BigDecimal valor) {
        if (situacao != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem ter o frete alterado.");
        }
        if (valor == null || valor.signum() < 0) {
            throw new IllegalArgumentException("O frete não pode ser nulo ou negativo.");
        }
        this.frete = valor;
    }

    // itens + frete
    public BigDecimal calcularValorTotal() {
        return calcularSubtotal().add(frete);
    }

    public BigDecimal calcularSubtotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : itens) {
            total = total.add(item.calcularSubtotal());
        }

        return total;
    }

    public boolean pagar(ProcessadorPagamento processador)
            throws EstoqueInsuficienteException {

        if (processador == null) {
            throw new IllegalArgumentException(
                    "Forma de pagamento é obrigatória");
        }

        if (itens.isEmpty()) {
            throw new IllegalStateException(
                    "Pedido sem itens não pode ser pago");
        }

        if (situacao != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException(
                    "Somente pedidos abertos podem ser pagos");
        }

        for (ItemPedido item : itens) {

            if (!item.getProduto().isAtivo()) {
                throw new IllegalStateException(
                        "Produto inativo: "
                        + item.getProduto().getNome());
            }

            if (!item.getProduto()
                    .temEstoqueDisponivel(item.getQuantidade())) {

                throw new EstoqueInsuficienteException(
                        item.getProduto(),
                        item.getQuantidade());
            }
        }

        boolean aprovado =
                processador.processar(calcularValorTotal());

        if (aprovado) {

            for (ItemPedido item : itens) {

                item.getProduto().baixarEstoque(
                        item.getQuantidade());
            }

            this.situacao = SituacaoDoPedido.PAGO;
            this.formaPagamento = processador;
            this.descricaoPagamento = processador.getDescricao();
            this.comprovante = processador.getComprovante();
        }

        return aprovado;
    }

    @Override
    public String toString() {

        return String.format(
                "Pedido %s - Cliente: %s - Data: %s - "
                + "%d item(ns) - Total: R$ %s - Situação: %s",
                numero,
                cliente.getNome(),
                data,
                itens.size(),
                calcularValorTotal().toPlainString(),
                situacao
        );
    }
}