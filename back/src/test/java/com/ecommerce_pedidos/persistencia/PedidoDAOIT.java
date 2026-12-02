package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;
import com.ecommerce_pedidos.excecao.*;

@EnabledIfEnvironmentVariable(named = "TESTAR_MYSQL", matches = "true")
class PedidoDAOIT {

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ItemPedidoDAO itemDAO = new ItemPedidoDAO();

    private Cliente cliente;
    private Produto produto;
    private Pedido pedido;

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
    }

    @AfterEach
    void limparCenario() throws SQLException {

        try (Connection c = ConexaoFactory.abrir()) {

            if (cliente != null && cliente.getId() != null) {
                excluir(c, "DELETE FROM pedido WHERE cliente_id = ?",
                        cliente.getId());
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

    // Métodos auxiliares

    private void excluir(Connection c, String sql, Long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    private void cadastrarPedido() throws EstoqueInsuficienteException {
        pedido.adicionarItem(produto, 2);
        pedidoDAO.salvar(pedido);
    }

    private Pedido consultarPedido() {
        return pedidoDAO.buscarPorId(pedido.getId()).orElseThrow();
    }

    private int consultarEstoque() {
        return produtoDAO.buscarPorId(produto.getId())
                .orElseThrow().getQuantidadeEmEstoque();
    }

    private Pix criarPix() {
        return new Pix(pedido.calcularValorTotal(), "teste@exemplo.com");
    }

    private void verificarPedidoAberto(int estoque) {
        Pedido atual = consultarPedido();

        assertEquals(SituacaoDoPedido.ABERTO, atual.getSituacao());
        assertEquals(estoque, consultarEstoque());
        assertNull(atual.getComprovante());
        assertNull(atual.getDescricaoPagamento());
    }

    // Testes CRUD

    @Test
    void deveCadastrarEConsultarPedido() throws Exception {

        cadastrarPedido();

        assertNotNull(pedido.getId());
        assertNotNull(pedido.getItens().get(0).getId());

        Pedido atual = consultarPedido();

        assertEquals(pedido.getNumero(), atual.getNumero());
        assertEquals(pedido.getData(), atual.getData());
        assertEquals(cliente.getId(), atual.getCliente().getId());
        assertEquals(SituacaoDoPedido.ABERTO, atual.getSituacao());
        assertEquals(1, atual.getItens().size());
        assertEquals(new BigDecimal("200.00"), atual.calcularValorTotal());

        assertTrue(pedidoDAO.listarTodos().stream()
                .anyMatch(p -> pedido.getId().equals(p.getId())));

        assertTrue(pedidoDAO.listarPorCliente(cliente.getId()).stream()
                .anyMatch(p -> pedido.getId().equals(p.getId())));

        assertTrue(pedidoDAO.listarPorSituacao(SituacaoDoPedido.ABERTO)
                .stream().anyMatch(p -> pedido.getId().equals(p.getId())));
    }

    @Test
    void deveAtualizarPedidoAberto() throws Exception {

        pedidoDAO.salvar(pedido);
        pedido.adicionarItem(produto, 2);
        pedidoDAO.salvar(pedido);

        assertEquals(1, consultarPedido().getItens().size());
        assertEquals(new BigDecimal("200.00"),
                consultarPedido().calcularValorTotal());
    }

    @Test
    void deveExcluirPedidoESeusItens() throws Exception {

        cadastrarPedido();

        Long itemId = pedido.getItens().get(0).getId();

        pedidoDAO.remover(pedido.getId());

        assertTrue(pedidoDAO.buscarPorId(pedido.getId()).isEmpty());
        assertTrue(itemDAO.listarPorPedido(pedido.getId()).isEmpty());
        assertTrue(itemDAO.buscarPorId(itemId).isEmpty());
    }

    // Testes de pagamento

    @Test
    void deveFinalizarPedidoViaPix() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoDAO.finalizarPedido(pedido.getId(), criarPix()));

        Pedido atual = consultarPedido();

        assertEquals(SituacaoDoPedido.PAGO, atual.getSituacao());
        assertEquals(18, consultarEstoque());
        assertNotNull(atual.getComprovante());
        assertNotNull(atual.getDescricaoPagamento());

        assertTrue(pedidoDAO.listarPorSituacao(SituacaoDoPedido.PAGO)
                .stream().anyMatch(p -> pedido.getId().equals(p.getId())));
    }

    @Test
    void devePreservarPedidoQuandoPagamentoRecusado() throws Exception {

        cadastrarPedido();

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        when(pagamento.processar(any(BigDecimal.class))).thenReturn(false);

        assertFalse(pedidoDAO.finalizarPedido(pedido.getId(), pagamento));

        verificarPedidoAberto(20);
    }

    @Test
    void deveImpedirPagamentoDuplicado() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoDAO.finalizarPedido(pedido.getId(), criarPix()));

        String comprovante = consultarPedido().getComprovante();

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> pedidoDAO.finalizarPedido(pedido.getId(), pagamento));

        assertInstanceOf(IllegalStateException.class, erro.getCause());
        verifyNoInteractions(pagamento);

        assertEquals(SituacaoDoPedido.PAGO, consultarPedido().getSituacao());
        assertEquals(18, consultarEstoque());
        assertEquals(comprovante, consultarPedido().getComprovante());
    }

    @Test
    void deveImpedirExclusaoDePedidoPago() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoDAO.finalizarPedido(pedido.getId(), criarPix()));

        assertThrows(RepositorioException.class,
                () -> pedidoDAO.remover(pedido.getId()));

        assertEquals(SituacaoDoPedido.PAGO, consultarPedido().getSituacao());
        assertEquals(1, itemDAO.listarPorPedido(pedido.getId()).size());
    }

    @Test
    void deveImpedirPagamentoComEstoqueInsuficiente() throws Exception {

        cadastrarPedido();

        produto.setQuantidadeEmEstoque(1);
        produtoDAO.salvar(produto);

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        assertThrows(EstoqueInsuficienteException.class,
                () -> pedidoDAO.finalizarPedido(pedido.getId(), pagamento));

        verifyNoInteractions(pagamento);
        verificarPedidoAberto(1);
    }

    // Testes de rollback

    @Test
    void deveExecutarRollbackNoCadastro() throws Exception {

        Produto invalido = new Produto("TESTE-" + UUID.randomUUID(),
                "Produto Nao Cadastrado", new BigDecimal("50.00"), 20);

        pedido.adicionarItem(produto, 2);
        pedido.adicionarItem(invalido, 1);

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> pedidoDAO.salvar(pedido));

        assertInstanceOf(IllegalArgumentException.class, erro.getCause());
        assertNull(pedido.getId());

        for (ItemPedido item : pedido.getItens()) {
            assertNull(item.getId());
        }

        assertTrue(pedidoDAO.listarPorCliente(cliente.getId()).isEmpty());
        assertEquals(20, consultarEstoque());
    }

    @Test
    void deveExecutarRollbackNaFinalizacao() throws Exception {

        cadastrarPedido();

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        when(pagamento.processar(any(BigDecimal.class))).thenReturn(true);
        when(pagamento.getDescricao()).thenReturn("X".repeat(200));
        when(pagamento.getComprovante()).thenReturn("COMPROVANTE-TESTE");

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> pedidoDAO.finalizarPedido(pedido.getId(), pagamento));

        SQLException causa = assertInstanceOf(SQLException.class,
                erro.getCause());

        assertEquals(1406, causa.getErrorCode());
        verificarPedidoAberto(20);

        assertEquals(1, consultarPedido().getItens().size());
        assertEquals(2, consultarPedido().getItens().get(0).getQuantidade());
    }

    // Integridade referencial

    @Test
    void deveProtegerClienteEProdutoVinculados() throws Exception {

        cadastrarPedido();

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> clienteDAO.remover(cliente.getId()));

        SQLException causa = assertInstanceOf(SQLException.class,
                erro.getCause());

        assertEquals(1451, causa.getErrorCode());

        try (Connection c = ConexaoFactory.abrir()) {

            SQLException erroProduto = assertThrows(SQLException.class,
                    () -> excluir(c, "DELETE FROM produto WHERE id = ?",
                            produto.getId()));

            assertEquals(1451, erroProduto.getErrorCode());
        }

        assertTrue(clienteDAO.buscarPorId(cliente.getId()).isPresent());
        assertTrue(produtoDAO.buscarPorId(produto.getId()).isPresent());
    }
}