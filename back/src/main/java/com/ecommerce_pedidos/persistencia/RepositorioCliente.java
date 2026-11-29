package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Cliente;

public interface RepositorioCliente {

    Cliente salvar(Cliente cliente);

    Optional<Cliente> buscarPorId(Long id);

    Optional<Cliente> buscarPorEmail(String email);

    List<Cliente> listarTodos();

    void remover(Long id);
}