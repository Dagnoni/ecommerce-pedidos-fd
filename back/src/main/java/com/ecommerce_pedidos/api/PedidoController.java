package com.ecommerce_pedidos.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.TreeMap;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.service.CheckoutService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PedidoController {

    public record ItemRequisicao(
            @NotNull(message = "Informe o produto.") @Positive(message = "Produto inválido.") Long produtoId,
            @NotNull(message = "Informe a quantidade.") @Positive(message = "A quantidade deve ser maior que zero.") Integer quantidade) {
    }

    public record PedidoRequisicao(
            @NotNull(message = "Informe o cliente.") @Positive(message = "Cliente inválido.") Long clienteId,
            @NotEmpty(message = "O pedido precisa de pelo menos um item.") List<@NotNull @Valid ItemRequisicao> itens,
            @NotNull(message = "Informe a forma de pagamento.") CheckoutService.Forma formaPagamento) {
    }

    // situacao ABERTO = aguardando pagamento (boleto)
    public record PedidoResposta(Long id, String numero, BigDecimal frete, BigDecimal total,
                                 SituacaoDoPedido situacao) {
    }

    private final CheckoutService checkout;

    public PedidoController(CheckoutService checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResposta criar(@Valid @RequestBody PedidoRequisicao dados)
            throws EstoqueInsuficienteException {
        var quantidades = new TreeMap<Long, Integer>();
        dados.itens().forEach(i -> quantidades.merge(i.produtoId(), i.quantidade(), Integer::sum));

        Pedido p = checkout.finalizarCompra(dados.clienteId(), quantidades, dados.formaPagamento());
        return new PedidoResposta(p.getId(), p.getNumero(), p.getFrete(), p.calcularValorTotal(), p.getSituacao());
    }
}
