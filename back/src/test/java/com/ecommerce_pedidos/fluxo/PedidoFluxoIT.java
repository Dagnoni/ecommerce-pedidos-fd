package com.ecommerce_pedidos.fluxo;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.modelo.pagamento.Pix;

/**
 * Fluxo do pedido: criação, itens, total,
 * pagamento e baixa de estoque.
 * Utiliza objetos reais.
 */
class PedidoFluxoIT {

    private Cliente cliente;
    private Produto notebook;
    private Produto mouse;

    @BeforeEach
    void prepararCenario() {
        cliente = new Cliente(
            "Ana", "12345678900", "ana@email.com",
            null, null, null, null, null, null, null
        );

        notebook = new Produto(
            "NTB-001", "Notebook",
            new BigDecimal("3000.00"), 5
        );

        mouse = new Produto(
            "MOU-001", "Mouse",
            new BigDecimal("50.00"), 10
        );
    }

    @Test
    @DisplayName("Deve criar, somar e pagar um pedido, baixando o estoque")
    void deveExecutarFluxoCompletoDePedido()
            throws EstoqueInsuficienteException {

        // Arrange
        Pedido pedido = new Pedido("PED-1", cliente);

        // Act
        pedido.adicionarItem(notebook, 2);

        boolean aprovado = pedido.pagar(
            new Pix(new BigDecimal("6000.00"), "ana@email.com")
        );

        // Assert
        assertAll(
            () -> assertTrue(aprovado),
            () -> assertEquals(0, new BigDecimal("6000.00")
                .compareTo(pedido.calcularValorTotal())),
            () -> assertEquals(
                SituacaoDoPedido.PAGO, pedido.getSituacao()),
            () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
            () -> assertEquals(1, pedido.getItens().size())
        );
    }

    @Test
    @DisplayName("Deve somar vários itens e recusar produtos duplicados")
    void deveSomarVariosItensSemDuplicar()
            throws EstoqueInsuficienteException {

        Pedido pedido = new Pedido("PED-2", cliente);

        pedido.adicionarItem(notebook, 1);
        pedido.adicionarItem(mouse, 3);

        pedido.adicionarItem(
            new Produto("TEC-001", "Teclado",
                new BigDecimal("150.00"), 4)
        );

        assertThrows(
            IllegalStateException.class,
            () -> pedido.adicionarItem(mouse, 1)
        );

        assertAll(
            () -> assertEquals(0, new BigDecimal("3300.00")
                .compareTo(pedido.calcularValorTotal())),
            () -> assertEquals(3, pedido.getItens().size()),
            () -> assertEquals(0, new BigDecimal("150.00")
                .compareTo(pedido.getItens().get(1).calcularSubtotal()))
        );
    }

    @Test
    @DisplayName("Deve manter o pedido utilizável quando o estoque é insuficiente")
    void devePreservarPedidoQuandoEstoqueInsuficiente()
            throws EstoqueInsuficienteException {

        Pedido pedido = new Pedido("PED-3", cliente);

        pedido.adicionarItem(mouse, 2);

        BigDecimal totalAntes = pedido.calcularValorTotal();

        EstoqueInsuficienteException erro = assertThrows(
            EstoqueInsuficienteException.class,
            () -> pedido.adicionarItem(notebook, 99)
        );

        assertAll(
            () -> assertSame(notebook, erro.getProduto()),
            () -> assertEquals(99, erro.getQuantidadeSolicitada()),
            () -> assertEquals(1, pedido.getItens().size()),
            () -> assertEquals(0,
                totalAntes.compareTo(pedido.calcularValorTotal())),
            () -> assertEquals(5, notebook.getQuantidadeEmEstoque()),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao())
        );

        pedido.adicionarItem(notebook, 1);

        assertEquals(2, pedido.getItens().size());
    }

    @Test
    @DisplayName("Deve recusar pagamento de pedido sem itens")
    void deveRecusarPagamentoDePedidoSemItens() {

        Pedido pedido = new Pedido("PED-4", cliente);

        assertThrows(
            IllegalStateException.class,
            () -> pedido.pagar(
                new Pix(new BigDecimal("10.00"), "ana@email.com"))
        );

        assertAll(
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertNull(pedido.getComprovante()),
            () -> assertEquals(0, pedido.getItens().size())
        );
    }

    @Test
    @DisplayName("Deve proteger a lista de itens contra alterações externas")
    void deveProtegerListaDeItens()
            throws EstoqueInsuficienteException {

        Pedido pedido = new Pedido("PED-5", cliente);

        pedido.adicionarItem(mouse, 1);

        assertThrows(
            UnsupportedOperationException.class,
            () -> pedido.getItens().clear()
        );

        assertEquals(1, pedido.getItens().size());
    }

    @Test
    @DisplayName("Deve recusar pagamento quando o estoque acaba antes da aprovação")
    void deveRecusarPagamentoQuandoEstoqueAcabouDepoisDeAdicionar()
            throws EstoqueInsuficienteException {

        Pedido pedidoDaAna = new Pedido("PED-6", cliente);
        Pedido pedidoDoBruno = new Pedido("PED-7", cliente);

        // Os dois pedidos solicitam o mesmo estoque.
        pedidoDaAna.adicionarItem(notebook, 5);
        pedidoDoBruno.adicionarItem(notebook, 5);

        pedidoDaAna.pagar(
            new Pix(new BigDecimal("15000.00"), "ana@email.com")
        );

        assertThrows(
            EstoqueInsuficienteException.class,
            () -> pedidoDoBruno.pagar(
                new Pix(new BigDecimal("15000.00"), "bruno@email.com"))
        );

        assertAll(
            () -> assertEquals(0, notebook.getQuantidadeEmEstoque()),
            () -> assertEquals(
                SituacaoDoPedido.PAGO, pedidoDaAna.getSituacao()),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedidoDoBruno.getSituacao()),
            () -> assertNull(pedidoDoBruno.getComprovante()),
            () -> assertNull(pedidoDoBruno.getFormaPagamento())
        );
    }
}