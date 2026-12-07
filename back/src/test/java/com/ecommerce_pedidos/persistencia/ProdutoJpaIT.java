package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.ecommerce_pedidos.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;

import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.excecao.RepositorioException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ProdutoJpaIT {

    @Autowired
    private JdbcTemplate jdbc;

        @Autowired
        private ProdutoService service;
        private Produto produto;
        private Long idCriado;

        @BeforeEach
        void prepararCenario() {

                idCriado = null;

                String codigo = "TESTE-" + UUID.randomUUID();

                produto = new Produto(
                                codigo,
                                "Teclado de Teste",
                                new BigDecimal("150.00"),
                                20);

                produto.setDescricao("Produto utilizado nos testes");
        }

        @AfterEach
        void limparCenario() {

                if (idCriado != null) {

                        jdbc.update("DELETE FROM produto WHERE id = ?", idCriado);
                }
        }

        private void cadastrarProduto() {

                service.salvar(produto);
                idCriado = produto.getId();
        }

        // ---------- CREATE ----------

        @Test
        @DisplayName("Deve cadastrar produto e gerar ID")
        void deveCadastrarProduto() {

                assertNull(produto.getId());

                cadastrarProduto();

                assertNotNull(produto.getId());

                Produto encontrado = service.buscarPorId(idCriado)
                                .orElseThrow();

                assertEquals(produto.getCodigo(), encontrado.getCodigo());
                assertEquals(produto.getNome(), encontrado.getNome());
                assertEquals(produto.getPreco(), encontrado.getPreco());
                assertTrue(encontrado.isAtivo());
        }

        // ---------- READ ----------

        @Test
        @DisplayName("Deve buscar produto pelo ID")
        void deveBuscarProdutoPorId() {

                cadastrarProduto();

                Produto encontrado = service.buscarPorId(idCriado)
                                .orElseThrow();

                assertEquals(idCriado, encontrado.getId());
                assertEquals(produto.getCodigo(), encontrado.getCodigo());
        }

        @Test
        @DisplayName("Deve buscar produtos pelo nome")
        void deveBuscarProdutoPorNome() {

                cadastrarProduto();

                boolean encontrado = service.buscarPorNome("Teclado de Teste")
                                .stream()
                                .anyMatch(p -> idCriado.equals(p.getId()));

                assertTrue(encontrado);
        }

        @Test
        @DisplayName("Deve listar produtos cadastrados")
        void deveListarProdutos() {

                cadastrarProduto();

                boolean encontrado = service.listarTodos()
                                .stream()
                                .anyMatch(p -> idCriado.equals(p.getId()));

                assertTrue(encontrado);
        }

        // ---------- UPDATE ----------

        @Test
        @DisplayName("Deve atualizar produto existente")
        void deveAtualizarProduto() {

                cadastrarProduto();

                produto.setNome("Teclado Atualizado");
                produto.setPreco(new BigDecimal("189.90"));
                produto.setQuantidadeEmEstoque(30);

                service.salvar(produto);

                Produto atualizado = service.buscarPorId(idCriado)
                                .orElseThrow();

                assertAll(
                                () -> assertEquals(idCriado, atualizado.getId()),
                                () -> assertEquals(
                                                "Teclado Atualizado", atualizado.getNome()),
                                () -> assertEquals(
                                                new BigDecimal("189.90"), atualizado.getPreco()),
                                () -> assertEquals(
                                                30, atualizado.getQuantidadeEmEstoque()));
        }

        // ---------- SOFT DELETE ----------

        @Test
        @DisplayName("Deve inativar produto")
        void deveInativarProduto() {

                cadastrarProduto();

                service.inativar(idCriado);

                Produto encontrado = service.buscarPorId(idCriado)
                                .orElseThrow();

                assertFalse(encontrado.isAtivo());
        }

        @Test
        @DisplayName("Deve reativar produto")
        void deveReativarProduto() {

                cadastrarProduto();

                service.inativar(idCriado);
                service.reativar(idCriado);

                Produto encontrado = service.buscarPorId(idCriado)
                                .orElseThrow();

                assertTrue(encontrado.isAtivo());
        }

        @Test
        @DisplayName("Deve realizar exclusão lógica do produto")
        void deveRemoverProduto() {

                cadastrarProduto();

                service.remover(idCriado);

                assertTrue(service.buscarPorId(idCriado).isPresent());

                assertFalse(service.buscarPorId(idCriado)
                                .orElseThrow().isAtivo());

                assertFalse(service.listarAtivos().stream()
                                .anyMatch(p -> idCriado.equals(p.getId())));
        }
        // ---------- EXCEÇÕES ----------

        @Test
        @DisplayName("Deve recusar código duplicado")
        void deveRecusarCodigoDuplicado() {

                cadastrarProduto();

                Produto duplicado = new Produto(
                                produto.getCodigo(),
                                "Outro Produto",
                                new BigDecimal("100.00"),
                                10);

                assertThrows(
                                RepositorioException.class,
                                () -> service.salvar(duplicado));
        }

        @Test
        @DisplayName("Deve recusar ID inválido")
        void deveRecusarIdInvalido() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> service.buscarPorId(null));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> service.inativar(0L));
        }
}