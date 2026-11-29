package com.ecommerce_pedidos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.ItemPedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;
import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;

public class PedidoDAO implements RepositorioPedido {

    private final ItemPedidoDAO itemPedidoDAO = new ItemPedidoDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();

    private static final String INSERIR =
            "INSERT INTO pedido (numero, data, cliente_id, "
            + "situacao, descricao_pagamento, comprovante) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String CONSULTAR =
            "SELECT p.*, "
            + "c.nome, c.cpf, c.email, c.telefone, "
            + "c.rua, c.bairro, c.numero_casa, "
            + "c.cidade, c.estado, c.pais_nacao "
            + "FROM pedido p "
            + "INNER JOIN cliente c ON p.cliente_id = c.id ";

    private static final String EXCLUIR =
            "DELETE FROM pedido "
            + "WHERE id = ? AND situacao = 'ABERTO'";

    private static final String FINALIZAR =
            "UPDATE pedido SET situacao = ?, "
            + "descricao_pagamento = ?, comprovante = ? "
            + "WHERE id = ? AND situacao = 'ABERTO'";

    // ---------- SALVAR ----------

    @Override
    public Pedido salvar(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Pedido não pode ser nulo.");
        }

        if (pedido.getId() == null) {
            return inserir(pedido);
        }

        atualizar(pedido);

        return pedido;
    }

    // ---------- CREATE ----------

    public Pedido inserir(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Pedido não pode ser nulo.");
        }

        if (pedido.getId() != null) {
            throw new IllegalArgumentException(
                    "Pedido já possui um ID.");
        }

        if (pedido.getCliente().getId() == null
                || pedido.getCliente().getId() <= 0) {

            throw new IllegalArgumentException(
                    "Cliente deve estar cadastrado no banco.");
        }

        if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException(
                    "Somente pedidos abertos podem ser cadastrados.");
        }

        List<ItemPedido> itensInseridos = new ArrayList<>();

        try (Connection c = ConexaoFactory.abrir()) {

            c.setAutoCommit(false);

            try {

                inserirPedido(c, pedido);

                for (ItemPedido item : pedido.getItens()) {

                    if (item.getId() != null) {
                        throw new IllegalArgumentException(
                                "Item já possui um ID.");
                    }

                    itensInseridos.add(item);

                    itemPedidoDAO.inserir(
                            c, pedido.getId(), item);
                }

                c.commit();

                return pedido;

            } catch (SQLException | RuntimeException e) {

                executarRollback(c, e);

                pedido.setId(null);

                for (ItemPedido item : itensInseridos) {
                    item.setId(null);
                }

                throw new RepositorioException(
                        "Falha ao cadastrar pedido e seus itens.", e);
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha na conexão do pedido.", e);
        }
    }

    // ---------- READ ----------

    @Override
    public Optional<Pedido> buscarPorId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        String sql = CONSULTAR + "WHERE p.id = ?";

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearPedido(c, rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar pedido por ID.", e);
        }
    }

    @Override
    public List<Pedido> listarTodos() {

        return listarPedidos(
                CONSULTAR + "ORDER BY p.id", null);
    }

    @Override
    public List<Pedido> listarPorCliente(Long clienteId) {

        if (clienteId == null || clienteId <= 0) {
            throw new IllegalArgumentException(
                    "O ID do cliente deve ser válido.");
        }

        return listarPedidos(
                CONSULTAR + "WHERE p.cliente_id = ? ORDER BY p.id",
                clienteId);
    }

    @Override
    public List<Pedido> listarPorSituacao(
            SituacaoDoPedido situacao) {

        if (situacao == null) {
            throw new IllegalArgumentException(
                    "A situação do pedido é obrigatória.");
        }

        return listarPedidos(
                CONSULTAR + "WHERE p.situacao = ? ORDER BY p.id",
                situacao.name());
    }

    // ---------- UPDATE ----------

    public void atualizar(Pedido pedido) {

        if (pedido == null) {
            throw new IllegalArgumentException(
                    "Pedido não pode ser nulo.");
        }

        if (pedido.getId() == null || pedido.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Pedido deve possuir um ID válido.");
        }

        if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException(
                    "Somente pedidos abertos podem ser atualizados.");
        }

        List<ItemPedido> itensInseridos = new ArrayList<>();

        String sql = "SELECT situacao FROM pedido "
                + "WHERE id = ? FOR UPDATE";

        try (Connection c = ConexaoFactory.abrir()) {

            c.setAutoCommit(false);

            try {

                try (PreparedStatement ps = c.prepareStatement(sql)) {

                    ps.setLong(1, pedido.getId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"ABERTO".equals(
                                        rs.getString("situacao"))) {

                            throw new RepositorioException(
                                    "Pedido inexistente ou não está aberto.");
                        }
                    }
                }

                for (ItemPedido item : pedido.getItens()) {

                    if (item.getId() == null) {

                        itensInseridos.add(item);

                        itemPedidoDAO.inserir(
                                c, pedido.getId(), item);
                    }
                }

                c.commit();

            } catch (SQLException | RuntimeException e) {

                executarRollback(c, e);

                for (ItemPedido item : itensInseridos) {
                    item.setId(null);
                }

                throw new RepositorioException(
                        "Falha ao atualizar pedido.", e);
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha na conexão do pedido.", e);
        }
    }

    // ---------- DELETE ----------

    @Override
    public void remover(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(EXCLUIR)) {

            ps.setLong(1, id);

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Pedido inexistente ou não está aberto.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao excluir pedido.", e);
        }
    }

    // ---------- FINALIZAÇÃO DO PEDIDO ----------

    public boolean finalizarPedido(
            Long id, ProcessadorPagamento processador)
            throws EstoqueInsuficienteException {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do pedido deve ser válido.");
        }

        if (processador == null) {
            throw new IllegalArgumentException(
                    "Forma de pagamento é obrigatória.");
        }

        try (Connection c = ConexaoFactory.abrir()) {

            c.setAutoCommit(false);

            try {

                Pedido pedido = buscarPedidoParaFinalizacao(c, id);

                if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
                    throw new IllegalStateException(
                            "Somente pedidos abertos podem ser pagos.");
                }

                // Processa o pagamento no modelo de negócio.
                boolean aprovado = pedido.pagar(processador);

                if (!aprovado) {
                    c.rollback();
                    return false;
                }

                // Atualiza o estoque no banco de dados.
                for (ItemPedido item : pedido.getItens()) {

                    produtoDAO.baixarEstoque(
                            c,
                            item.getProduto().getId(),
                            item.getQuantidade());
                }

                // Atualiza a situação e os dados do pagamento.
                try (PreparedStatement ps =
                             c.prepareStatement(FINALIZAR)) {

                    ps.setString(1, pedido.getSituacao().name());
                    ps.setString(2, pedido.getDescricaoPagamento());
                    ps.setString(3, pedido.getComprovante());
                    ps.setLong(4, id);

                    int linhas = ps.executeUpdate();

                    if (linhas == 0) {
                        throw new RepositorioException(
                                "Não foi possível finalizar o pedido.");
                    }
                }

                c.commit();

                return true;

            } catch (EstoqueInsuficienteException e) {

                executarRollback(c, e);

                throw e;

            } catch (SQLException | RuntimeException e) {

                executarRollback(c, e);

                throw new RepositorioException(
                        "Falha ao finalizar pedido.", e);
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha na conexão do pedido.", e);
        }
    }

    // ---------- MÉTODOS AUXILIARES ----------

    private List<Pedido> listarPedidos(
            String sql, Object parametro) {

        List<Pedido> pedidos = new ArrayList<>();

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            if (parametro != null) {
                ps.setObject(1, parametro);
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    pedidos.add(mapearPedido(c, rs));
                }
            }

            return pedidos;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao listar pedidos.", e);
        }
    }

    private void inserirPedido(Connection c, Pedido pedido)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, pedido.getNumero());
            ps.setDate(2, Date.valueOf(pedido.getData()));
            ps.setLong(3, pedido.getCliente().getId());
            ps.setString(4, pedido.getSituacao().name());
            ps.setString(5, pedido.getDescricaoPagamento());
            ps.setString(6, pedido.getComprovante());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Nenhum pedido foi cadastrado.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    pedido.setId(rs.getLong(1));

                } else {
                    throw new RepositorioException(
                            "Não foi possível recuperar o ID do pedido.");
                }
            }
        }
    }

    private Pedido mapearPedido(Connection c, ResultSet rs)
            throws SQLException {

        Cliente cliente = new Cliente(
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email"),
                rs.getString("telefone"),
                rs.getString("rua"),
                rs.getString("bairro"),
                rs.getObject("numero_casa", Integer.class),
                rs.getString("cidade"),
                rs.getString("estado"),
                rs.getString("pais_nacao")
        );

        cliente.setId(rs.getLong("cliente_id"));

        Long pedidoId = rs.getLong("id");

        List<ItemPedido> itens =
                itemPedidoDAO.listarPorPedido(c, pedidoId);

        return Pedido.reconstruir(
                pedidoId,
                rs.getString("numero"),
                cliente,
                rs.getDate("data").toLocalDate(),
                SituacaoDoPedido.valueOf(rs.getString("situacao")),
                rs.getString("descricao_pagamento"),
                rs.getString("comprovante"),
                itens
        );
    }

    private Pedido buscarPedidoParaFinalizacao(
            Connection c, Long id) throws SQLException {

        // Bloqueia o pedido durante a transação.
        String sqlPedido = "SELECT id FROM pedido "
                + "WHERE id = ? FOR UPDATE";

        try (PreparedStatement ps = c.prepareStatement(sqlPedido)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    throw new RepositorioException(
                            "Pedido não encontrado.");
                }
            }
        }

        // Bloqueia os produtos e itens associados ao pedido.
        String sqlProdutos = "SELECT p.id FROM produto p "
                + "INNER JOIN item_pedido i ON p.id = i.produto_id "
                + "WHERE i.pedido_id = ? "
                + "ORDER BY p.id FOR UPDATE";

        try (PreparedStatement ps = c.prepareStatement(sqlProdutos)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Consome os registros bloqueados.
                }
            }
        }

        // Recupera o pedido completo.
        String sql = CONSULTAR + "WHERE p.id = ?";

        try (PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearPedido(c, rs);
                }

                throw new RepositorioException(
                        "Pedido não encontrado.");
            }
        }
    }

    private void executarRollback(Connection c, Exception erro) {

        try {
            c.rollback();

        } catch (SQLException erroRollback) {
            erro.addSuppressed(erroRollback);
        }
    }
}