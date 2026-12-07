package com.ecommerce_pedidos.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.ecommerce_pedidos.service.ValidacaoPersistencia.exigirDado;
import static com.ecommerce_pedidos.service.ValidacaoPersistencia.idValido;

@Service
@Transactional(readOnly = true)
public class ClienteService {
    private final RepositorioCliente clientes;

    public ClienteService(RepositorioCliente clientes) {
        this.clientes = clientes;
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
        return clientes.findFirstByEmailOrderById(email.trim());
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
}
