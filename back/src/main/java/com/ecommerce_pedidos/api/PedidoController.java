package com.ecommerce_pedidos.api;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.TreeMap;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.service.CheckoutService;
import com.ecommerce_pedidos.service.PedidoService;
import com.ecommerce_pedidos.service.ClienteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Autenticado
public class PedidoController {

    public record ItemRequisicao(
            @NotNull(message = "Informe o produto.") @Positive(message = "Produto inválido.") Long produtoId,
            @NotNull(message = "Informe a quantidade.") @Positive(message = "A quantidade deve ser maior que zero.") Integer quantidade) {
    }

    public record PedidoRequisicao(
            @Positive(message = "Cliente inválido.") Long clienteId,
            @NotEmpty(message = "O pedido precisa de pelo menos um item.") List<@NotNull @Valid ItemRequisicao> itens,
            @NotNull(message = "Informe a forma de pagamento.") CheckoutService.Forma formaPagamento) {
    }

    public record ItemResposta(Long produtoId, String nome, int quantidade, BigDecimal precoUnitario) {
    }

    // situacao ABERTO = aguardando pagamento (boleto)
    public record PedidoResposta(Long id, String numero, BigDecimal frete, BigDecimal total,
                                 SituacaoDoPedido situacao, List<ItemResposta> itens) {
        static PedidoResposta de(Pedido pedido) {
            var itens = pedido.getItens().stream()
                    .map(i -> new ItemResposta(i.getProduto().getId(), i.getProduto().getNome(),
                            i.getQuantidade(), i.getPrecoPraticado()))
                    .toList();
            return new PedidoResposta(pedido.getId(), pedido.getNumero(), pedido.getFrete(),
                    pedido.calcularValorTotal(), pedido.getSituacao(), itens);
        }
    }

    private final CheckoutService checkout;
    private final PedidoService pedidos;
    private final ClienteService clientes;

    public PedidoController(CheckoutService checkout, PedidoService pedidos, ClienteService clientes) {
        this.checkout = checkout;
        this.pedidos = pedidos;
        this.clientes = clientes;
    }

    @GetMapping("/pedidos")
    public List<PedidoResposta> listar(@RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario) {
        var resultado = "ADMIN".equalsIgnoreCase(usuario.getPerfil())
                ? pedidos.listarTodos() : pedidos.listarPorCliente(usuario.getId());
        return resultado.stream().map(PedidoResposta::de).toList();
    }

    @GetMapping("/pedidos/{id}")
    public PedidoResposta buscar(@PathVariable Long id,
                                 @RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario) {
        Pedido pedido = pedidos.buscarPorId(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pedido não encontrado."));
        ContaController.exigirAcesso(usuario, pedido.getCliente().getId());
        return PedidoResposta.de(pedido);
    }

    @GetMapping("/clientes/{id}/pedidos")
    public List<PedidoResposta> listarPorCliente(@PathVariable Long id,
                                                 @RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario) {
        ContaController.exigirAcesso(usuario, id);
        clientes.buscarPorId(id).orElseThrow(ContaController::naoEncontrado);
        return pedidos.listarPorCliente(id).stream().map(PedidoResposta::de).toList();
    }

    @PostMapping("/pedidos")
    public ResponseEntity<PedidoResposta> criar(@Valid @RequestBody PedidoRequisicao dados,
                                               @RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario)
            throws EstoqueInsuficienteException {
        if (dados.clienteId() != null && !dados.clienteId().equals(usuario.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "O pedido deve pertencer à conta autenticada.");
        }
        var quantidades = new TreeMap<Long, Integer>();
        try {
            dados.itens().forEach(i -> quantidades.merge(i.produtoId(), i.quantidade(), Math::addExact));
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Quantidade total acima do limite permitido.");
        }

        Pedido p = checkout.finalizarCompra(usuario.getId(), quantidades, dados.formaPagamento());
        return ResponseEntity.created(URI.create("/pedidos/" + p.getId())).body(PedidoResposta.de(p));
    }
}
