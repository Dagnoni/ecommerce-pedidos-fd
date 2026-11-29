package com.ecommerce_pedidos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.excecao.RepositorioException;

public class ProdutoDAO implements RepositorioProduto {

    private static final String INSERIR =
            "INSERT INTO produto (codigo, nome, descricao, preco, "
            + "quantidade_em_estoque, ativo) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String ATUALIZAR =
            "UPDATE produto SET nome = ?, descricao = ?, preco = ?, "
            + "quantidade_em_estoque = ?, ativo = ? "
            + "WHERE id = ?";

    private static final String ALTERAR_STATUS =
            "UPDATE produto SET ativo = ? WHERE id = ?";

    // ---------- SALVAR ----------

    @Override
    public Produto salvar(Produto produto) {

        if (produto == null) {
            throw new IllegalArgumentException(
                    "Produto não pode ser nulo.");
        }

        if (produto.getId() == null) {
            return inserir(produto);
        }

        atualizar(produto);

        return produto;
    }

    // ---------- CREATE ----------

    public Produto inserir(Produto produto) {

        if (produto == null) {
            throw new IllegalArgumentException(
                    "Produto não pode ser nulo.");
        }

        if (produto.getId() != null) {
            throw new IllegalArgumentException(
                    "Produto já possui um ID.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(
                     INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produto.getCodigo());
            ps.setString(2, produto.getNome());
            ps.setString(3, produto.getDescricao());
            ps.setBigDecimal(4, produto.getPreco());
            ps.setInt(5, produto.getQuantidadeEmEstoque());
            ps.setBoolean(6, produto.isAtivo());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Nenhum produto foi cadastrado.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    produto.setId(rs.getLong(1));
                } else {
                    throw new RepositorioException(
                            "Não foi possível recuperar o ID do produto.");
                }
            }

            return produto;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao cadastrar produto.", e);
        }
    }

    // ---------- READ ----------

    @Override
    public List<Produto> listarTodos() {

        String sql = "SELECT * FROM produto";

        List<Produto> produtos = new ArrayList<>();

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produtos.add(mapearProduto(rs));
            }

            return produtos;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao listar produtos.", e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do produto deve ser válido.");
        }

        String sql = "SELECT * FROM produto WHERE id = ?";

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearProduto(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar produto por ID.", e);
        }
    }

    @Override
    public List<Produto> buscarPorNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                    "O nome do produto não pode ser vazio.");
        }

        String sql = "SELECT * FROM produto WHERE nome LIKE ?";

        List<Produto> produtos = new ArrayList<>();

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, "%" + nome.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    produtos.add(mapearProduto(rs));
                }
            }

            return produtos;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar produtos por nome.", e);
        }
    }

    // ---------- UPDATE ----------

    public void atualizar(Produto produto) {

        if (produto == null) {
            throw new IllegalArgumentException(
                    "Produto não pode ser nulo.");
        }

        if (produto.getId() == null || produto.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Produto deve possuir um ID válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(ATUALIZAR)) {

            ps.setString(1, produto.getNome());
            ps.setString(2, produto.getDescricao());
            ps.setBigDecimal(3, produto.getPreco());
            ps.setInt(4, produto.getQuantidadeEmEstoque());
            ps.setBoolean(5, produto.isAtivo());
            ps.setLong(6, produto.getId());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Produto não encontrado para atualização.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao atualizar produto.", e);
        }
    }

    // ---------- SOFT DELETE ----------

    @Override
    public void inativar(Long id) {
        alterarStatus(id, false);
    }

    @Override
    public void reativar(Long id) {
        alterarStatus(id, true);
    }

    @Override
    public void remover(Long id) {
        inativar(id);
    }
public void baixarEstoque(Connection c, Long id, int quantidade)
        throws SQLException {

    if (id == null || id <= 0) {
        throw new IllegalArgumentException(
                "O ID do produto deve ser válido.");
    }

    if (quantidade <= 0) {
        throw new IllegalArgumentException(
                "A quantidade deve ser positiva.");
    }

    String sql = "UPDATE produto "
            + "SET quantidade_em_estoque = quantidade_em_estoque - ? "
            + "WHERE id = ? "
            + "AND ativo = TRUE "
            + "AND quantidade_em_estoque >= ?";

    try (PreparedStatement ps = c.prepareStatement(sql)) {

        ps.setInt(1, quantidade);
        ps.setLong(2, id);
        ps.setInt(3, quantidade);

        int linhas = ps.executeUpdate();

        if (linhas == 0) {
            throw new RepositorioException(
                    "Produto inexistente, inativo ou com estoque insuficiente.");
        }
    }
}
    // ---------- MÉTODOS AUXILIARES ----------

    private void alterarStatus(Long id, boolean ativo) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do produto deve ser válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(ALTERAR_STATUS)) {

            ps.setBoolean(1, ativo);
            ps.setLong(2, id);

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Produto não encontrado.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao alterar status do produto.", e);
        }
    }

    private Produto mapearProduto(ResultSet rs) throws SQLException {

        Produto produto = new Produto(
                rs.getString("codigo"),
                rs.getString("nome"),
                rs.getBigDecimal("preco"),
                rs.getInt("quantidade_em_estoque")
        );

        produto.setId(rs.getLong("id"));
        produto.setDescricao(rs.getString("descricao"));

        if (!rs.getBoolean("ativo")) {
            produto.desativar();
        }

        return produto;
    }
}