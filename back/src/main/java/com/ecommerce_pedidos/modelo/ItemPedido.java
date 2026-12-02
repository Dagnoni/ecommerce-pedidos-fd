package com.ecommerce_pedidos.modelo;

import java.math.BigDecimal;

public class ItemPedido {

    private Long id;

    private final Produto produto;
    private final int quantidade;
    private final BigDecimal precoPraticado;

    // Construtor com validações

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

    // Identificador do banco de dados

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // Getters

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public BigDecimal getPrecoPraticado() {
        return precoPraticado;
    }

    // Método de negócio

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