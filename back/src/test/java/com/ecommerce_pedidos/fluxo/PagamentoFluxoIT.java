package com.ecommerce_pedidos.fluxo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.modelo.pagamento.Boleto;
import com.ecommerce_pedidos.modelo.pagamento.CartaoCredito;
import com.ecommerce_pedidos.modelo.pagamento.Dinheiro;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;

/**
 * Fluxo de pagamento utilizando Mockito e
 * implementações reais das formas de pagamento.
 */
@ExtendWith(MockitoExtension.class)
class PagamentoFluxoIT {

    @Mock
    ProcessadorPagamento processador;

    private Pedido pedido;
    private Produto notebook;

    @BeforeEach
    void prepararCenario()
            throws EstoqueInsuficienteException {

        Cliente cliente = new Cliente(
            "Ana", "12345678900", "ana@email.com",
            null, null, null, null, null, null, null
        );

        notebook = new Produto(
            "NTB-001", "Notebook",
            new BigDecimal("3000.00"), 5
        );

        pedido = new Pedido("PED-1", cliente);
        pedido.adicionarItem(notebook, 2);
    }

    @Test
    @DisplayName("Deve pagar e baixar estoque quando o processador aprova")
    void devePagarEBaixarEstoqueQuandoProcessadorAprova()
            throws EstoqueInsuficienteException {

        when(processador.processar(any(BigDecimal.class)))
            .thenReturn(true);

        when(processador.getComprovante())
            .thenReturn("COMP-123");

        boolean aprovado = pedido.pagar(processador);

        assertAll(
            () -> assertTrue(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.PAGO, pedido.getSituacao()),
            () -> assertEquals("COMP-123", pedido.getComprovante()),
            () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
            () -> assertSame(processador, pedido.getFormaPagamento())
        );

        verify(processador).processar(new BigDecimal("6000.00"));
    }

    @Test
    @DisplayName("Deve manter o pedido aberto quando o pagamento é recusado")
    void deveManterPedidoAbertoQuandoProcessadorRecusa()
            throws EstoqueInsuficienteException {

        when(processador.processar(any())).thenReturn(false);

        boolean aprovado = pedido.pagar(processador);

        assertAll(
            () -> assertFalse(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertEquals(5, notebook.getQuantidadeEmEstoque()),
            () -> assertEquals(1, pedido.getItens().size()),
            () -> assertNull(pedido.getComprovante()),
            () -> assertNull(pedido.getFormaPagamento()),
            () -> verify(processador, never()).getComprovante()
        );
    }

    @Test
    @DisplayName("Deve permitir nova tentativa após pagamento recusado")
    void devePermitirNovaTentativaDepoisDeRecusa()
            throws EstoqueInsuficienteException {

        when(processador.processar(any())).thenReturn(false);

        pedido.pagar(processador);

        boolean aprovado = pedido.pagar(
            new Dinheiro(new BigDecimal("6000.00"))
        );

        assertAll(
            () -> assertTrue(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.PAGO, pedido.getSituacao()),
            () -> assertEquals(3, notebook.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Deve impedir cobrança duplicada de pedido pago")
    void deveRecusarPagarPedidoJaPago()
            throws EstoqueInsuficienteException {

        when(processador.processar(any())).thenReturn(true);
        when(processador.getComprovante()).thenReturn("COMP-1");

        pedido.pagar(processador);

        assertThrows(
            IllegalStateException.class,
            () -> pedido.pagar(processador)
        );

        assertAll(
            () -> assertEquals(3, notebook.getQuantidadeEmEstoque()),
            () -> verify(processador, times(1)).processar(any())
        );
    }

    @Test
    @DisplayName("Deve recusar processador nulo")
    void deveRecusarProcessadorNulo() {

        assertThrows(
            IllegalArgumentException.class,
            () -> pedido.pagar(null)
        );

        assertAll(
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertEquals(5, notebook.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Deve manter pedido aberto enquanto boleto aguarda compensação")
    void deveManterPedidoAbertoAoPagarComBoleto()
            throws EstoqueInsuficienteException {

        Boleto boleto = new Boleto(
            new BigDecimal("6000.00"),
            "34191-0001",
            LocalDate.now().plusDays(3)
        );

        boolean aprovado = pedido.pagar(boleto);

        assertAll(
            () -> assertFalse(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertEquals(5, notebook.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Deve pagar com cartão em três parcelas")
    void devePagarComCartaoEmTresParcelas()
            throws EstoqueInsuficienteException {

        CartaoCredito cartao = new CartaoCredito(
            new BigDecimal("6000.00"),
            "4111111111111111", 3
        );

        boolean aprovado = pedido.pagar(cartao);

        assertAll(
            () -> assertTrue(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.PAGO, pedido.getSituacao()),
            () -> assertTrue(
                pedido.getComprovante().startsWith("CARTAO-1111-")),
            () -> assertEquals(3, notebook.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Deve recusar dinheiro insuficiente sem baixar estoque")
    void deveRecusarDinheiroInsuficiente()
            throws EstoqueInsuficienteException {

        boolean aprovado = pedido.pagar(
            new Dinheiro(new BigDecimal("100.00"))
        );

        assertAll(
            () -> assertFalse(aprovado),
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertEquals(5, notebook.getQuantidadeEmEstoque())
        );
    }

    @Test
    @DisplayName("Não deve cobrar o cliente quando o estoque é insuficiente")
    void naoDeveCobrarQuandoEstoqueInsuficiente()
            throws EstoqueInsuficienteException {

        // Outra operação reduz o estoque disponível.
        notebook.baixarEstoque(4);

        assertThrows(
            EstoqueInsuficienteException.class,
            () -> pedido.pagar(processador)
        );

        assertAll(
            () -> assertEquals(
                SituacaoDoPedido.ABERTO, pedido.getSituacao()),
            () -> assertEquals(1, notebook.getQuantidadeEmEstoque()),
            () -> assertNull(pedido.getComprovante()),
            () -> assertNull(pedido.getFormaPagamento())
        );

        verify(processador, never()).processar(any());
        verify(processador, never()).getComprovante();
    }
}