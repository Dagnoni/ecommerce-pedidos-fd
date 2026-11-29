package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;

public interface RepositorioPedido {

    Pedido salvar(Pedido pedido);

    Optional<Pedido> buscarPorId(Long id);

    List<Pedido> listarTodos();

    List<Pedido> listarPorCliente(Long clienteId);

    List<Pedido> listarPorSituacao(SituacaoDoPedido situacao);

    void remover(Long id);
}