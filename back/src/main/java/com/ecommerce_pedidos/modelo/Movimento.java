package com.ecommerce_pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Movimentação de estoque registrada pelo administrador. Vendas do site vêm dos pedidos pagos. */
@Entity
@Table(name = "movimento")
public class Movimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private Produto produto;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 10, nullable = false)
    private TipoMovimento tipo;

    @Column(nullable = false)
    private int quantidade;

    @Column(name = "valor_unitario", precision = 12, scale = 2, nullable = false)
    private BigDecimal valorUnitario;

    @Column(length = 255)
    private String motivo;

    // agrupa as linhas de uma mesma venda (usado pelos dados de demonstração)
    @Column(name = "pedido_ref")
    private Long pedidoRef;

    protected Movimento() {
    }

    public Movimento(Produto produto, LocalDate data, TipoMovimento tipo, int quantidade, String motivo) {
        this.produto = produto;
        this.data = data;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.valorUnitario = produto.getPreco();
        this.motivo = motivo;
    }

    public Long getId() { return id; }
    public Produto getProduto() { return produto; }
    public LocalDate getData() { return data; }
    public TipoMovimento getTipo() { return tipo; }
    public int getQuantidade() { return quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public String getMotivo() { return motivo; }
    public Long getPedidoRef() { return pedidoRef; }
}
