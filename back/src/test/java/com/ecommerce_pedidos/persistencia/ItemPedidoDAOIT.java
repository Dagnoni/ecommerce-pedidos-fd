package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import com.ecommerce_pedidos.modelo.*;
import com.ecommerce_pedidos.modelo.pagamento.Pix;
import com.ecommerce_pedidos.excecao.RepositorioException;

@EnabledIfEnvironmentVariable(named = "TESTAR_MYSQL", matches = "true")
class ItemPedidoDAOIT {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ItemPedidoDAO itemDAO = new ItemPedidoDAO();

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

        clienteDAO.salvar(cliente);

        produto = new Produto("TESTE-" + UUID.randomUUID(),
                "Produto Teste", new BigDecimal("100.00"), 20);

        produtoDAO.salvar(produto);

        pedido = new Pedido("TESTE-" + UUID.randomUUID(), cliente);
        pedidoDAO.salvar(pedido);

        item = new ItemPedido(produto, 2, produto.getPreco());
    }

    @AfterEach
    void limparCenario() throws SQLException {

        try (Connection c = ConexaoFactory.abrir()) {

            if (pedido != null && pedido.getId() != null) {
                excluir(c, "DELETE FROM pedido WHERE id = ?",
                        pedido.getId());
            }

            if (produto != null && produto.getId() != null) {
                excluir(c, "DELETE FROM produto WHERE id = ?",
                        produto.getId());
            }

            if (cliente != null && cliente.getId() != null) {
                excluir(c, "DELETE FROM cliente WHERE id = ?",
                        cliente.getId());
            }
        }
    }

    // Metodos auxiliares

    private void excluir(Connection c, String sql, Long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private void cadastrarItem() {
        itemDAO.inserir(pedido.getId(), item);
    }

    private ItemPedido consultarItem() {
        return itemDAO.buscarPorId(item.getId()).orElseThrow();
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
                itemDAO.listarPorPedido(pedido.getId()).size());

        assertEquals(item.getId(),
                itemDAO.listarPorPedido(pedido.getId()).get(0).getId());
    }

    @Test
    void deveAtualizarItem() {

        cadastrarItem();

        ItemPedido atualizado = new ItemPedido(
                produto, 5, item.getPrecoPraticado());

        atualizado.setId(item.getId());

        itemDAO.atualizar(atualizado);

        assertEquals(5, consultarItem().getQuantidade());
        assertEquals(new BigDecimal("500.00"),
                consultarItem().calcularSubtotal());
    }

    @Test
    void deveRemoverItem() {

        cadastrarItem();

        itemDAO.remover(item.getId());

        assertTrue(itemDAO.buscarPorId(item.getId()).isEmpty());
        assertTrue(itemDAO.listarPorPedido(pedido.getId()).isEmpty());
    }

    // Testes de regras e restricoes

    @Test
    void deveImpedirProdutoDuplicado() {

        cadastrarItem();

        ItemPedido duplicado = new ItemPedido(
                produto, 1, produto.getPreco());

        assertThrows(RepositorioException.class,
                () -> itemDAO.inserir(pedido.getId(), duplicado));

        assertEquals(1,
                itemDAO.listarPorPedido(pedido.getId()).size());
    }

    @Test
    void deveRecusarIdInvalido() {

        assertThrows(IllegalArgumentException.class,
                () -> itemDAO.buscarPorId(null));

        assertThrows(IllegalArgumentException.class,
                () -> itemDAO.remover(0L));

        assertThrows(IllegalArgumentException.class,
                () -> itemDAO.inserir(null, item));
    }

    @Test
    void devePreservarPrecoPraticado() {

        cadastrarItem();

        produto.setPreco(new BigDecimal("150.00"));
        produto.desativar();
        produtoDAO.salvar(produto);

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

        assertTrue(pedidoDAO.finalizarPedido(pedido.getId(), pix));

        ItemPedido novo = new ItemPedido(
                produto, 1, produto.getPreco());

        RepositorioException erro = assertThrows(
                RepositorioException.class,
                () -> itemDAO.inserir(pedido.getId(), novo));

        assertEquals("Pedido inexistente ou não está aberto.",
                erro.getMessage());

        ItemPedido atualizado = new ItemPedido(
                produto, 5, produto.getPreco());

        atualizado.setId(item.getId());

        assertThrows(RepositorioException.class,
                () -> itemDAO.atualizar(atualizado));

        assertThrows(RepositorioException.class,
                () -> itemDAO.remover(item.getId()));

        assertEquals(2, consultarItem().getQuantidade());
        assertEquals(1,
                itemDAO.listarPorPedido(pedido.getId()).size());
    }
}