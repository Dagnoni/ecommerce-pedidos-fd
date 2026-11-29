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
import com.ecommerce_pedidos.modelo.ItemPedido;
import com.ecommerce_pedidos.excecao.RepositorioException;

public class ItemPedidoDAO implements RepositorioItemPedido {

    private static final String INSERIR =
            "INSERT INTO item_pedido "
            + "(pedido_id, produto_id, quantidade, preco_praticado) "
            + "SELECT id, ?, ?, ? FROM pedido "
            + "WHERE id = ? AND situacao = 'ABERTO'";

    private static final String CONSULTAR =
            "SELECT i.id AS item_id, i.quantidade, i.preco_praticado, "
            + "p.id AS produto_id, p.codigo, p.nome, p.descricao, "
            + "p.preco, p.quantidade_em_estoque, p.ativo "
            + "FROM item_pedido i "
            + "INNER JOIN produto p ON i.produto_id = p.id ";

    private static final String ATUALIZAR =
            "UPDATE item_pedido i "
            + "INNER JOIN pedido p ON i.pedido_id = p.id "
            + "SET i.produto_id = ?, i.quantidade = ?, "
            + "i.preco_praticado = ? "
            + "WHERE i.id = ? AND p.situacao = 'ABERTO'";

    private static final String EXCLUIR =
            "DELETE i FROM item_pedido i "
            + "INNER JOIN pedido p ON i.pedido_id = p.id "
            + "WHERE i.id = ? AND p.situacao = 'ABERTO'";

    // ---------- CREATE ----------

    @Override
    public ItemPedido inserir(Long pedidoId, ItemPedido item) {

        try (Connection c = ConexaoFactory.abrir()) {

            return inserir(c, pedidoId, item);

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao inserir item do pedido.", e);
        }
    }

    public ItemPedido inserir(Connection c, Long pedidoId,
                              ItemPedido item) throws SQLException {

        if (pedidoId == null || pedidoId <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        if (item == null) {
            throw new IllegalArgumentException(
                    "Item do pedido não pode ser nulo.");
        }

        if (item.getId() != null) {
            throw new IllegalArgumentException(
                    "Item já possui um ID.");
        }

        if (item.getProduto().getId() == null
                || item.getProduto().getId() <= 0) {

            throw new IllegalArgumentException(
                    "Produto deve estar cadastrado no banco.");
        }

        try (PreparedStatement ps = c.prepareStatement(
                INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, item.getProduto().getId());
            ps.setInt(2, item.getQuantidade());
            ps.setBigDecimal(3, item.getPrecoPraticado());
            ps.setLong(4, pedidoId);

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Pedido inexistente ou não está aberto.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    item.setId(rs.getLong(1));
                } else {
                    throw new RepositorioException(
                            "Não foi possível recuperar o ID do item.");
                }
            }

            return item;
        }
    }

    // ---------- READ ----------

    @Override
    public Optional<ItemPedido> buscarPorId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser válido.");
        }

        String sql = CONSULTAR + "WHERE i.id = ?";

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearItem(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar item por ID.", e);
        }
    }

    @Override
    public List<ItemPedido> listarPorPedido(Long pedidoId) {

        try (Connection c = ConexaoFactory.abrir()) {

            return listarPorPedido(c, pedidoId);

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao listar itens do pedido.", e);
        }
    }

    public List<ItemPedido> listarPorPedido(
            Connection c, Long pedidoId) throws SQLException {

        if (pedidoId == null || pedidoId <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        String sql = CONSULTAR + "WHERE i.pedido_id = ?";

        List<ItemPedido> itens = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, pedidoId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    itens.add(mapearItem(rs));
                }
            }
        }

        return itens;
    }

    // ---------- UPDATE ----------

    @Override
    public void atualizar(ItemPedido item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Item não pode ser nulo.");
        }

        if (item.getId() == null || item.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Item deve possuir um ID válido.");
        }

        if (item.getProduto().getId() == null
                || item.getProduto().getId() <= 0) {

            throw new IllegalArgumentException(
                    "Produto deve estar cadastrado no banco.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(ATUALIZAR)) {

            ps.setLong(1, item.getProduto().getId());
            ps.setInt(2, item.getQuantidade());
            ps.setBigDecimal(3, item.getPrecoPraticado());
            ps.setLong(4, item.getId());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Item inexistente ou pedido não está aberto.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao atualizar item do pedido.", e);
        }
    }

    // ---------- DELETE ----------

    @Override
    public void remover(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do item deve ser válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(EXCLUIR)) {

            ps.setLong(1, id);

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Item inexistente ou pedido não está aberto.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao excluir item do pedido.", e);
        }
    }

    // ---------- MÉTODO AUXILIAR ----------

    private ItemPedido mapearItem(ResultSet rs) throws SQLException {

        Produto produto = new Produto(
                rs.getString("codigo"),
                rs.getString("nome"),
                rs.getBigDecimal("preco"),
                rs.getInt("quantidade_em_estoque")
        );

        produto.setId(rs.getLong("produto_id"));
        produto.setDescricao(rs.getString("descricao"));

        if (!rs.getBoolean("ativo")) {
            produto.desativar();
        }

        ItemPedido item = new ItemPedido(
                produto,
                rs.getInt("quantidade"),
                rs.getBigDecimal("preco_praticado")
        );

        item.setId(rs.getLong("item_id"));

        return item;
    }
}