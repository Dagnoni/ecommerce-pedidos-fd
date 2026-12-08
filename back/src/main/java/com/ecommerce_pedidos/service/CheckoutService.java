package com.ecommerce_pedidos.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.SortedMap;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.modelo.pagamento.Boleto;
import com.ecommerce_pedidos.modelo.pagamento.CartaoCredito;
import com.ecommerce_pedidos.modelo.pagamento.Pix;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import com.ecommerce_pedidos.persistencia.RepositorioProduto;
import com.ecommerce_pedidos.utils.PedidosUtils;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Cria o pedido e processa o pagamento em uma única transação. */
@Service
public class CheckoutService {

    public enum Forma { PIX, BOLETO, CARTAO_CREDITO }

    private final RepositorioCliente clientes;
    private final RepositorioProduto produtos;
    private final PedidoService pedidos;

    public CheckoutService(RepositorioCliente clientes, RepositorioProduto produtos,
                           PedidoService pedidos) {
        this.clientes = clientes;
        this.produtos = produtos;
        this.pedidos = pedidos;
    }

    /** @param quantidades produtoId e quantidade, em ordem crescente de id */
    @Transactional(rollbackFor = EstoqueInsuficienteException.class)
    public Pedido finalizarCompra(Long clienteId, SortedMap<Long, Integer> quantidades, Forma forma)
            throws EstoqueInsuficienteException {
        Cliente cliente = clientes.findById(clienteId).orElseThrow(
                () -> new IllegalArgumentException("Cliente não encontrado. Entre na sua conta novamente."));

        Pedido pedido = new Pedido(cliente);
        for (var entrada : quantidades.entrySet()) {
            // bloqueia antes de ler o estoque; a ordem por id evita deadlock entre compras
            Produto produto = produtos.buscarParaEscrita(entrada.getKey()).orElseThrow(
                    () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
            pedido.adicionarItem(produto, entrada.getValue());
        }

        double frete = PedidosUtils.calcularFrete(0, pedido.calcularSubtotal().doubleValue());
        pedido.aplicarFrete(BigDecimal.valueOf(frete).setScale(2, RoundingMode.HALF_UP));

        pedidos.salvar(pedido);
        pedidos.finalizarPedido(pedido.getId(), processador(forma, pedido.calcularValorTotal()));
        return pedido;
    }

    // pagamento simulado: o front não envia dados de cartão
    private ProcessadorPagamento processador(Forma forma, BigDecimal total) {
        return switch (forma) {
            case PIX -> new Pix(total, "simulacao");
            case BOLETO -> new Boleto(total, "34191-" + System.currentTimeMillis(), LocalDate.now().plusDays(3));
            case CARTAO_CREDITO -> new CartaoCredito(total, "0000", 1);
        };
    }
}
