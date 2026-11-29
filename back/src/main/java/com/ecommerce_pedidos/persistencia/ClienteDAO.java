package com.ecommerce_pedidos.persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.excecao.RepositorioException;

public class ClienteDAO implements RepositorioCliente {

    private static final String INSERIR =
            "INSERT INTO cliente (nome, cpf, email, telefone, rua, "
            + "bairro, numero_casa, cidade, estado, pais_nacao) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ATUALIZAR =
            "UPDATE cliente SET nome = ?, cpf = ?, email = ?, "
            + "telefone = ?, rua = ?, bairro = ?, numero_casa = ?, "
            + "cidade = ?, estado = ?, pais_nacao = ? "
            + "WHERE id = ?";

    private static final String EXCLUIR =
            "DELETE FROM cliente WHERE id = ?";

    // ---------- SALVAR ----------

    @Override
    public Cliente salvar(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente não pode ser nulo.");
        }

        if (cliente.getId() == null) {
            return inserir(cliente);
        }

        atualizar(cliente);

        return cliente;
    }

    // ---------- CREATE ----------

    public Cliente inserir(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente não pode ser nulo.");
        }

        if (cliente.getId() != null) {
            throw new IllegalArgumentException(
                    "Cliente já possui um ID.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(
                     INSERIR, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNome());
            ps.setString(2, cliente.getCpf());
            ps.setString(3, cliente.getEmail());
            ps.setString(4, cliente.getTelefone());
            ps.setString(5, cliente.getRua());
            ps.setString(6, cliente.getBairro());
            ps.setObject(7, cliente.getNumeroCasa());
            ps.setString(8, cliente.getCidade());
            ps.setString(9, cliente.getEstado());
            ps.setString(10, cliente.getPaisNacao());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Nenhum cliente foi cadastrado.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    cliente.setId(rs.getLong(1));
                } else {
                    throw new RepositorioException(
                            "Não foi possível recuperar o ID do cliente.");
                }
            }

            return cliente;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao cadastrar cliente.", e);
        }
    }

    // ---------- READ ----------

    @Override
    public List<Cliente> listarTodos() {

        String sql = "SELECT * FROM cliente";

        List<Cliente> clientes = new ArrayList<>();

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }

            return clientes;

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao listar clientes.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do cliente deve ser válido.");
        }

        String sql = "SELECT * FROM cliente WHERE id = ?";

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar cliente por ID.", e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "O e-mail não pode ser vazio.");
        }

        String sql = "SELECT * FROM cliente WHERE email = ?";

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao buscar cliente por e-mail.", e);
        }
    }

    // ---------- UPDATE ----------

    public void atualizar(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "Cliente não pode ser nulo.");
        }

        if (cliente.getId() == null || cliente.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Cliente deve possuir um ID válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(ATUALIZAR)) {

            ps.setString(1, cliente.getNome());
            ps.setString(2, cliente.getCpf());
            ps.setString(3, cliente.getEmail());
            ps.setString(4, cliente.getTelefone());
            ps.setString(5, cliente.getRua());
            ps.setString(6, cliente.getBairro());
            ps.setObject(7, cliente.getNumeroCasa());
            ps.setString(8, cliente.getCidade());
            ps.setString(9, cliente.getEstado());
            ps.setString(10, cliente.getPaisNacao());
            ps.setLong(11, cliente.getId());

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Cliente não encontrado para atualização.");
            }

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao atualizar cliente.", e);
        }
    }

    // ---------- DELETE ----------

    @Override
    public void remover(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "O ID do cliente deve ser válido.");
        }

        try (Connection c = ConexaoFactory.abrir();
             PreparedStatement ps = c.prepareStatement(EXCLUIR)) {

            ps.setLong(1, id);

            int linhas = ps.executeUpdate();

            if (linhas == 0) {
                throw new RepositorioException(
                        "Cliente não encontrado para exclusão.");
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            throw new RepositorioException(
                    "Cliente possui registros vinculados "
                    + "e não pode ser excluído.", e);

        } catch (SQLException e) {
            throw new RepositorioException(
                    "Falha ao excluir cliente.", e);
        }
    }

    // ---------- MÉTODO AUXILIAR ----------

    private Cliente mapearCliente(ResultSet rs) throws SQLException {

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
                rs.getString("pais_nacao"));

        cliente.setId(rs.getLong("id"));

        return cliente;
    }
}