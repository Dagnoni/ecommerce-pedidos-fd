package com.ecommerce_pedidos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.ecommerce_pedidos.utils.PedidosUtils;
import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;

public class Pedido {

    private Long id;

    private final String numero;
    private final LocalDate data;
    private final Cliente cliente;
    private final List<ItemPedido> itens = new ArrayList<>();

    private SituacaoDoPedido situacao = SituacaoDoPedido.ABERTO;
    private ProcessadorPagamento formaPagamento;
    private String descricaoPagamento;
    private String comprovante;

    // ---------- CONSTRUTORES ----------

    public Pedido(String numero, Cliente cliente) {
        this(numero, cliente, LocalDate.now());
    }

    public Pedido(Cliente cliente) {
        this(PedidosUtils.gerarNumeroDoPedido(), cliente);
    }

    private Pedido(String numero, Cliente cliente, LocalDate data) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Pedido exige um cliente");
        }

        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "Número do pedido é obrigatório");
        }

        if (data == null) {
            throw new IllegalArgumentException(
                    "Data do pedido é obrigatória");
        }

        this.numero = numero.trim();
        this.cliente = cliente;
        this.data = data;
    }

    // ---------- RECONSTRUÇÃO DO BANCO ----------

    public static Pedido reconstruir(
            Long id,
            String numero,
            Cliente cliente,
            LocalDate data,
            SituacaoDoPedido situacao,
            String descricaoPagamento,
            String comprovante,
            List<ItemPedido> itens) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        if (situacao == null) {
            throw new IllegalArgumentException(
                    "A situação do pedido é obrigatória.");
        }

        if (itens == null || itens.contains(null)) {
            throw new IllegalArgumentException(
                    "A lista de itens deve ser válida.");
        }

        Pedido pedido = new Pedido(numero, cliente, data);

        pedido.id = id;
        pedido.situacao = situacao;
        pedido.descricaoPagamento = descricaoPagamento;
        pedido.comprovante = comprovante;
        pedido.itens.addAll(itens);

        return pedido;
    }

    // ---------- IDENTIFICADOR ----------

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    // ---------- GETTERS ----------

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

    // ---------- ADICIONAR ITEM ----------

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

        itens.add(
                new ItemPedido(
                        produto,
                        quantidade,
                        produto.getPreco())
        );
    }

    public void adicionarItem(Produto produto)
            throws EstoqueInsuficienteException {

        adicionarItem(produto, 1);
    }

    // ---------- VALOR TOTAL ----------

    public BigDecimal calcularValorTotal() {

        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedido item : itens) {
            total = total.add(item.calcularSubtotal());
        }

        return total;
    }

    // ---------- PAGAMENTO ----------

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

    // ---------- TOSTRING ----------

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