package com.ecommerce_pedidos.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import com.ecommerce_pedidos.persistencia.RepositorioPedido;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.ecommerce_pedidos.service.ValidacaoPersistencia.exigirDado;
import static com.ecommerce_pedidos.service.ValidacaoPersistencia.idValido;

@Service
@Transactional(readOnly = true)
public class ClienteService {
    private final RepositorioCliente clientes;
    private final RepositorioPedido pedidos;

    public ClienteService(RepositorioCliente clientes, RepositorioPedido pedidos) {
        this.clientes = clientes;
        this.pedidos = pedidos;
    }

    @Transactional
    public Cliente salvar(Cliente cliente) {
        exigirDado(cliente, "Cliente não pode ser nulo.");
        if (cliente.getId() != null) {
            buscarPorId(cliente.getId()).orElseThrow(
                    () -> new RepositorioException("Cliente não encontrado."));
        }
        try {
            return clientes.saveAndFlush(cliente);
        } catch (DataAccessException e) {
            throw new RepositorioException("Falha ao salvar cliente.", e);
        }
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clientes.findById(idValido(id));
    }

    public Optional<Cliente> buscarPorEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O e-mail não pode ser vazio.");
        }
        return clientes.findFirstByEmailOrderById(Cliente.normalizarEmail(email));
    }

    public List<Cliente> listarTodos() {
        return clientes.findAll();
    }

    @Transactional
    public void remover(Long id) {
        Cliente cliente = buscarPorId(id).orElseThrow(
                () -> new RepositorioException("Cliente não encontrado."));
        try {
            clientes.delete(Objects.requireNonNull(cliente));
            clientes.flush();
        } catch (DataAccessException e) {
            throw new RepositorioException("Falha ao excluir cliente.", e);
        }
    }

    @Transactional
    public void removerConta(Long id) {
        if (pedidos.existsByClienteId(id)) {
            throw new IllegalStateException("Não é possível excluir um cliente vinculado a pedidos.");
        }
        remover(id);
    }
}
