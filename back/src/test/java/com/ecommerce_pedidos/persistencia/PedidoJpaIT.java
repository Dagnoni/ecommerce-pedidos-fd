package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.*;
import com.ecommerce_pedidos.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import com.ecommerce_pedidos.modelo.*;
import com.ecommerce_pedidos.modelo.pagamento.Pix;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;
import com.ecommerce_pedidos.excecao.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PedidoJpaIT {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PlatformTransactionManager transacoes;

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
    }

    @AfterEach
    void limparCenario() {

        if (cliente != null && cliente.getId() != null) {
            jdbc.update("DELETE FROM pedido WHERE cliente_id = ?",
                    cliente.getId());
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

    // Métodos auxiliares

    private void cadastrarPedido() throws EstoqueInsuficienteException {
        pedido.adicionarItem(produto, 2);
        pedidoService.salvar(pedido);
    }

    private Pedido consultarPedido() {
        return pedidoService.buscarPorId(pedido.getId()).orElseThrow();
    }

    private int consultarEstoque() {
        return produtoService.buscarPorId(produto.getId())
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

        assertTrue(pedidoService.listarTodos().stream()
                .anyMatch(p -> pedido.getId().equals(p.getId())));

        assertTrue(pedidoService.listarPorCliente(cliente.getId()).stream()
                .anyMatch(p -> pedido.getId().equals(p.getId())));

        assertTrue(pedidoService.listarPorSituacao(SituacaoDoPedido.ABERTO)
                .stream().anyMatch(p -> pedido.getId().equals(p.getId())));
    }

    @Test
    void deveAtualizarPedidoAberto() throws Exception {

        pedidoService.salvar(pedido);
        pedido.adicionarItem(produto, 2);
        pedidoService.salvar(pedido);

        assertEquals(1, consultarPedido().getItens().size());
        assertEquals(new BigDecimal("200.00"),
                consultarPedido().calcularValorTotal());
    }

    @Test
    void deveExcluirPedidoESeusItens() throws Exception {

        cadastrarPedido();

        Long itemId = pedido.getItens().get(0).getId();

        pedidoService.remover(pedido.getId());

        assertTrue(pedidoService.buscarPorId(pedido.getId()).isEmpty());
        assertTrue(itemService.listarPorPedido(pedido.getId()).isEmpty());
        assertTrue(itemService.buscarPorId(itemId).isEmpty());
    }

    // Testes de pagamento

    @Test
    void deveFinalizarPedidoViaPix() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoService.finalizarPedido(pedido.getId(), criarPix()));

        Pedido atual = consultarPedido();

        assertEquals(SituacaoDoPedido.PAGO, atual.getSituacao());
        assertEquals(18, consultarEstoque());
        assertNotNull(atual.getComprovante());
        assertNotNull(atual.getDescricaoPagamento());

        assertTrue(pedidoService.listarPorSituacao(SituacaoDoPedido.PAGO)
                .stream().anyMatch(p -> pedido.getId().equals(p.getId())));
    }

    @Test
    void devePreservarPedidoQuandoPagamentoRecusado() throws Exception {

        cadastrarPedido();

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        when(pagamento.processar(any(BigDecimal.class))).thenReturn(false);

        assertFalse(pedidoService.finalizarPedido(pedido.getId(), pagamento));

        verificarPedidoAberto(20);
    }

    @Test
    void deveImpedirPagamentoDuplicado() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoService.finalizarPedido(pedido.getId(), criarPix()));

        String comprovante = consultarPedido().getComprovante();

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> pedidoService.finalizarPedido(pedido.getId(), pagamento));

        assertInstanceOf(IllegalStateException.class,
                NestedExceptionUtils.getMostSpecificCause(Objects.requireNonNull(erro)));
        verifyNoInteractions(pagamento);

        assertEquals(SituacaoDoPedido.PAGO, consultarPedido().getSituacao());
        assertEquals(18, consultarEstoque());
        assertEquals(comprovante, consultarPedido().getComprovante());
    }

    @Test
    void deveProcessarApenasUmaVezQuandoDoisPagamentosDisputamOPedido() throws Exception {
        cadastrarPedido();
        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);
        when(pagamento.processar(any(BigDecimal.class))).thenReturn(true);

        Callable<Boolean> tentativa = () -> {
            try {
                return pedidoService.finalizarPedido(pedido.getId(), pagamento);
            } catch (RepositorioException e) {
                assertInstanceOf(IllegalStateException.class, e.getCause());
                return false;
            }
        };

        assertEquals(1, executarEmParalelo(tentativa, tentativa));
        verify(pagamento, times(1)).processar(new BigDecimal("200.00"));
        assertEquals(SituacaoDoPedido.PAGO, consultarPedido().getSituacao());
        assertEquals(18, consultarEstoque());
    }

    @Test
    void deveProtegerEstoqueQuandoDoisPedidosDisputamAsMesmasUnidades() throws Exception {
        produto.setQuantidadeEmEstoque(2);
        produtoService.salvar(produto);
        cadastrarPedido();
        Pedido outro = new Pedido("TESTE-" + UUID.randomUUID(), cliente);
        outro.adicionarItem(produto, 2);
        pedidoService.salvar(outro);

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);
        when(pagamento.processar(any(BigDecimal.class))).thenReturn(true);

        assertEquals(1, executarEmParalelo(
                () -> pagarSeHouverEstoque(pedido.getId(), pagamento),
                () -> pagarSeHouverEstoque(outro.getId(), pagamento)));
        verify(pagamento, times(1)).processar(new BigDecimal("200.00"));
        assertEquals(0, consultarEstoque());
        assertEquals(1, pedidoService.listarPorCliente(cliente.getId()).stream()
                .filter(p -> p.getSituacao() == SituacaoDoPedido.PAGO).count());
    }

    private boolean pagarSeHouverEstoque(Long id, ProcessadorPagamento pagamento) {
        try {
            return pedidoService.finalizarPedido(id, pagamento);
        } catch (EstoqueInsuficienteException e) {
            return false;
        }
    }

    private int executarEmParalelo(Callable<Boolean> primeira, Callable<Boolean> segunda)
            throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CyclicBarrier inicio = new CyclicBarrier(2);
        try {
            Future<Boolean> resultado1 = executor.submit(() -> {
                inicio.await(10, TimeUnit.SECONDS);
                return primeira.call();
            });
            Future<Boolean> resultado2 = executor.submit(() -> {
                inicio.await(10, TimeUnit.SECONDS);
                return segunda.call();
            });
            int aprovados = resultado1.get(20, TimeUnit.SECONDS) ? 1 : 0;
            return aprovados + (resultado2.get(20, TimeUnit.SECONDS) ? 1 : 0);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void deveImpedirExclusaoDePedidoPago() throws Exception {

        cadastrarPedido();

        assertTrue(pedidoService.finalizarPedido(pedido.getId(), criarPix()));

        assertThrows(RepositorioException.class,
                () -> pedidoService.remover(pedido.getId()));

        assertEquals(SituacaoDoPedido.PAGO, consultarPedido().getSituacao());
        assertEquals(1, itemService.listarPorPedido(pedido.getId()).size());
    }

    @Test
    void deveImpedirPagamentoComEstoqueInsuficiente() throws Exception {

        cadastrarPedido();

        produto.setQuantidadeEmEstoque(1);
        produtoService.salvar(produto);

        ProcessadorPagamento pagamento = mock(ProcessadorPagamento.class);

        assertThrows(EstoqueInsuficienteException.class,
                () -> pedidoService.finalizarPedido(pedido.getId(), pagamento));

        verifyNoInteractions(pagamento);
        verificarPedidoAberto(1);
    }

    // Testes de rollback

    @Test
    void deveExecutarRollbackNoCadastro() throws Exception {

        Produto invalido = new Produto("TESTE-" + UUID.randomUUID(),
                "Produto Nao Cadastrado", new BigDecimal("50.00"), 20);

        pedido.adicionarItem(produto, 2);
        invalido.setId(Long.MAX_VALUE);
        pedido.adicionarItem(invalido, 1);

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> pedidoService.salvar(pedido));

        SQLException causa = assertInstanceOf(SQLException.class,
                NestedExceptionUtils.getMostSpecificCause(Objects.requireNonNull(erro)));
        assertEquals("23000", causa.getSQLState());
        assertTrue(causa.getErrorCode() == 1216 || causa.getErrorCode() == 1452);
        assertNull(pedido.getId());

        for (ItemPedido item : pedido.getItens()) {
            assertNull(item.getId());
        }

        assertTrue(pedidoService.listarPorCliente(cliente.getId()).isEmpty());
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
                () -> pedidoService.finalizarPedido(pedido.getId(), pagamento));

        SQLException causa = assertInstanceOf(SQLException.class,
                NestedExceptionUtils.getMostSpecificCause(Objects.requireNonNull(erro)));

        assertEquals(1406, causa.getErrorCode());
        verificarPedidoAberto(20);

        assertEquals(1, consultarPedido().getItens().size());
        assertEquals(2, consultarPedido().getItens().get(0).getQuantidade());
    }

    @Test
    void deveReverterStatusEEstoqueDepoisDeSincronizarComOBanco() throws Exception {
        cadastrarPedido();

        new TransactionTemplate(Objects.requireNonNull(transacoes)).executeWithoutResult(transacao -> {
            assertDoesNotThrow(() -> assertTrue(
                    pedidoService.finalizarPedido(pedido.getId(), criarPix())));
            assertEquals("PAGO", jdbc.queryForObject(
                    "SELECT situacao FROM pedido WHERE id = ?", String.class, pedido.getId()));
            assertEquals(18, jdbc.queryForObject(
                    "SELECT quantidade_em_estoque FROM produto WHERE id = ?",
                    Integer.class, produto.getId()));
            transacao.setRollbackOnly();
        });

        verificarPedidoAberto(20);
    }

    // Integridade referencial

    @Test
    void deveProtegerClienteEProdutoVinculados() throws Exception {

        cadastrarPedido();

        RepositorioException erro = assertThrows(RepositorioException.class,
                () -> clienteService.remover(cliente.getId()));

        SQLException causa = assertInstanceOf(SQLException.class,
                NestedExceptionUtils.getMostSpecificCause(Objects.requireNonNull(erro)));

        verificarExclusaoBloqueada(causa);

        DataAccessException erroProduto = assertThrows(DataAccessException.class,
                () -> jdbc.update("DELETE FROM produto WHERE id = ?",
                        produto.getId()));

        SQLException causaProduto = assertInstanceOf(SQLException.class,
                erroProduto.getMostSpecificCause());
        verificarExclusaoBloqueada(causaProduto);

        assertTrue(clienteService.buscarPorId(cliente.getId()).isPresent());
        assertTrue(produtoService.buscarPorId(produto.getId()).isPresent());
    }

    private void verificarExclusaoBloqueada(SQLException causa) {
        assertEquals("23000", causa.getSQLState());
        assertTrue(causa.getErrorCode() == 1217 || causa.getErrorCode() == 1451);
    }
}
