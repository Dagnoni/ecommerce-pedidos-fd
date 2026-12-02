package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.excecao.RepositorioException;

@EnabledIfEnvironmentVariable(named = "TESTAR_MYSQL", matches = "true")
class ProdutoDAOIT {

        private RepositorioProduto dao;
        private Produto produto;
        private Long idCriado;

        @BeforeEach
        void prepararCenario() {

                dao = new ProdutoDAO();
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
        void limparCenario() throws SQLException {

                if (idCriado != null) {

                        String sql = "DELETE FROM produto WHERE id = ?";

                        try (Connection c = ConexaoFactory.abrir();
                                        PreparedStatement ps = c.prepareStatement(sql)) {

                                ps.setLong(1, idCriado);
                                ps.executeUpdate();
                        }
                }
        }

        private void cadastrarProduto() {

                dao.salvar(produto);
                idCriado = produto.getId();
        }

        // ---------- CREATE ----------

        @Test
        @DisplayName("Deve cadastrar produto e gerar ID")
        void deveCadastrarProduto() {

                assertNull(produto.getId());

                cadastrarProduto();

                assertNotNull(produto.getId());

                Produto encontrado = dao.buscarPorId(idCriado)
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

                Produto encontrado = dao.buscarPorId(idCriado)
                                .orElseThrow();

                assertEquals(idCriado, encontrado.getId());
                assertEquals(produto.getCodigo(), encontrado.getCodigo());
        }

        @Test
        @DisplayName("Deve buscar produtos pelo nome")
        void deveBuscarProdutoPorNome() {

                cadastrarProduto();

                boolean encontrado = dao.buscarPorNome("Teclado de Teste")
                                .stream()
                                .anyMatch(p -> idCriado.equals(p.getId()));

                assertTrue(encontrado);
        }

        @Test
        @DisplayName("Deve listar produtos cadastrados")
        void deveListarProdutos() {

                cadastrarProduto();

                boolean encontrado = dao.listarTodos()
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

                dao.salvar(produto);

                Produto atualizado = dao.buscarPorId(idCriado)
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

                dao.inativar(idCriado);

                Produto encontrado = dao.buscarPorId(idCriado)
                                .orElseThrow();

                assertFalse(encontrado.isAtivo());
        }

        @Test
        @DisplayName("Deve reativar produto")
        void deveReativarProduto() {

                cadastrarProduto();

                dao.inativar(idCriado);
                dao.reativar(idCriado);

                Produto encontrado = dao.buscarPorId(idCriado)
                                .orElseThrow();

                assertTrue(encontrado.isAtivo());
        }

        @Test
        @DisplayName("Deve realizar exclusão lógica do produto")
        void deveRemoverProduto() {

                cadastrarProduto();

                dao.remover(idCriado);

                assertTrue(dao.buscarPorId(idCriado).isPresent());

                assertFalse(dao.buscarPorId(idCriado)
                                .orElseThrow().isAtivo());

                assertFalse(dao.listarAtivos().stream()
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
                                () -> dao.salvar(duplicado));
        }

        @Test
        @DisplayName("Deve recusar ID inválido")
        void deveRecusarIdInvalido() {

                assertThrows(
                                IllegalArgumentException.class,
                                () -> dao.buscarPorId(null));

                assertThrows(
                                IllegalArgumentException.class,
                                () -> dao.inativar(0L));
        }
}