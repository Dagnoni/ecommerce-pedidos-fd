package com.ecommerce_pedidos.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "item_pedido")
public class ItemPedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;
    @Column(nullable = false)
    private int quantidade;
    @Column(name = "preco_praticado", precision = 12, scale = 2, nullable = false)
    private BigDecimal precoPraticado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false, updatable = false)
    private Pedido pedido;

    void vincularAo(Pedido pedido) {
        if (this.pedido != null && this.pedido != pedido) {
            throw new IllegalArgumentException("Item já vinculado a outro pedido.");
        }
        this.pedido = pedido;
    }

    public void atualizarDados(ItemPedido dados) {
        this.produto = dados.produto;
        this.quantidade = dados.quantidade;
        this.precoPraticado = dados.precoPraticado;
    }

    protected ItemPedido() {
    }

    public ItemPedido(Produto produto, int quantidade,
                      BigDecimal precoPraticado) {

        if (produto == null) {
            throw new IllegalArgumentException(
                    "O produto não pode ser nulo."
            );
        }

        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                    "A quantidade deve ser maior que zero."
            );
        }

        if (precoPraticado == null
                || precoPraticado.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "O preço não pode ser nulo ou negativo."
            );
        }

        this.produto = produto;
        this.quantidade = quantidade;
        this.precoPraticado = precoPraticado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produto getProduto() {
        return produto;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoPraticado() {
        return precoPraticado;
    }

    public BigDecimal calcularSubtotal() {

        return precoPraticado.multiply(
                BigDecimal.valueOf(quantidade)
        );
    }

    @Override
    public String toString() {

        return String.format(
                "ItemPedido [Produto: %s, Quantidade: %d, "
                + "Preço Praticado: R$ %s, Subtotal: R$ %s]",
                produto.getNome(),
                quantidade,
                precoPraticado.toPlainString(),
                calcularSubtotal().toPlainString()
        );
    }
}
