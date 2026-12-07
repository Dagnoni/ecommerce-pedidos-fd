package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.*;
import com.ecommerce_pedidos.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import com.ecommerce_pedidos.modelo.*;
import com.ecommerce_pedidos.modelo.pagamento.Pix;
import com.ecommerce_pedidos.excecao.RepositorioException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ItemPedidoJpaIT {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ClienteService clienteService;
    @Autowired
    private ProdutoService produtoService;
    @Autowired
    private PedidoService pedidoService;
    @Autowired
    private ItemPedidoService itemService;

    private Cliente cliente;
    private Produto produto;
    private Pedido pedido;
    private ItemPedido item;

    @BeforeEach
    void prepararCenario() {

        String cpf = String.format("%011d",
                ThreadLocalRandom.current().nextLong(100_000_000_000L));

        cliente = new Cliente("Cliente Teste", cpf,
                UUID.randomUUID() + "@exemplo.com",
                null, null, null, null, null, null, null);

        clienteService.salvar(cliente);

        produto = new Produto("TESTE-" + UUID.randomUUID(),
                "Produto Teste", new BigDecimal("100.00"), 20);

        produtoService.salvar(produto);

        pedido = new Pedido("TESTE-" + UUID.randomUUID(), cliente);
        pedidoService.salvar(pedido);

        item = new ItemPedido(produto, 2, produto.getPreco());
    }

    @AfterEach
    void limparCenario() {

        if (pedido != null && pedido.getId() != null) {
            jdbc.update("DELETE FROM pedido WHERE id = ?",
                    pedido.getId());
        }

        if (produto != null && produto.getId() != null) {
            jdbc.update("DELETE FROM produto WHERE id = ?",
                    produto.getId());
        }

        if (cliente != null && cliente.getId() != null) {
            jdbc.update("DELETE FROM cliente WHERE id = ?",
                    cliente.getId());
        }
    }

    // Metodos auxiliares

    private void cadastrarItem() {
        itemService.inserir(pedido.getId(), item);
    }

    private ItemPedido consultarItem() {
        return itemService.buscarPorId(item.getId()).orElseThrow();
    }

    // Testes CRUD

    @Test
    void deveCadastrarEConsultarItem() {

        cadastrarItem();

        assertNotNull(item.getId());
        assertEquals(produto.getId(), consultarItem().getProduto().getId());
        assertEquals(2, consultarItem().getQuantidade());
        assertEquals(new BigDecimal("100.00"),
                consultarItem().getPrecoPraticado());
    }

    @Test
    void deveListarItensDoPedido() {

        cadastrarItem();

        assertEquals(1,
                itemService.listarPorPedido(pedido.getId()).size());

        assertEquals(item.getId(),
                itemService.listarPorPedido(pedido.getId()).get(0).getId());
    }

    @Test
    void deveAtualizarItem() {

        cadastrarItem();

        ItemPedido atualizado = new ItemPedido(
                produto, 5, item.getPrecoPraticado());

        atualizado.setId(item.getId());

        itemService.atualizar(atualizado);

        assertEquals(5, consultarItem().getQuantidade());
        assertEquals(new BigDecimal("500.00"),
                consultarItem().calcularSubtotal());
    }

    @Test
    void deveRemoverItem() {

        cadastrarItem();

        itemService.remover(item.getId());

        assertTrue(itemService.buscarPorId(item.getId()).isEmpty());
        assertTrue(itemService.listarPorPedido(pedido.getId()).isEmpty());
    }

    // Testes de regras e restricoes

    @Test
    void deveImpedirProdutoDuplicado() {

        cadastrarItem();

        ItemPedido duplicado = new ItemPedido(
                produto, 1, produto.getPreco());

        assertThrows(RepositorioException.class,
                () -> itemService.inserir(pedido.getId(), duplicado));

        assertEquals(1,
                itemService.listarPorPedido(pedido.getId()).size());
    }

    @Test
    void deveRecusarIdInvalido() {

        assertThrows(IllegalArgumentException.class,
                () -> itemService.buscarPorId(null));

        assertThrows(IllegalArgumentException.class,
                () -> itemService.remover(0L));

        assertThrows(IllegalArgumentException.class,
                () -> itemService.inserir(null, item));
    }

    @Test
    void devePreservarPrecoPraticado() {

        cadastrarItem();

        produto.setPreco(new BigDecimal("150.00"));
        produto.desativar();
        produtoService.salvar(produto);

        ItemPedido encontrado = consultarItem();

        assertEquals(new BigDecimal("150.00"),
                encontrado.getProduto().getPreco());

        assertEquals(new BigDecimal("100.00"),
                encontrado.getPrecoPraticado());

        assertEquals(new BigDecimal("200.00"),
                encontrado.calcularSubtotal());

        assertFalse(encontrado.getProduto().isAtivo());
    }

    @Test
    void deveProtegerItensDePedidoPago() throws Exception {

        cadastrarItem();

        Pix pix = new Pix(
                new BigDecimal("200.00"), "teste@exemplo.com");

        assertTrue(pedidoService.finalizarPedido(pedido.getId(), pix));

        ItemPedido novo = new ItemPedido(
                produto, 1, produto.getPreco());

        RepositorioException erro = assertThrows(
                RepositorioException.class,
                () -> itemService.inserir(pedido.getId(), novo));

        assertEquals("Pedido inexistente ou não está aberto.",
                erro.getMessage());

        ItemPedido atualizado = new ItemPedido(
                produto, 5, produto.getPreco());

        atualizado.setId(item.getId());

        assertThrows(RepositorioException.class,
                () -> itemService.atualizar(atualizado));

        assertThrows(RepositorioException.class,
                () -> itemService.remover(item.getId()));

        assertEquals(2, consultarItem().getQuantidade());
        assertEquals(1,
                itemService.listarPorPedido(pedido.getId()).size());
    }
}