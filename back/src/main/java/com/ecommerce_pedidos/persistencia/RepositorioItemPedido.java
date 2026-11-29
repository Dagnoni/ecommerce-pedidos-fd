package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.ItemPedido;

public interface RepositorioItemPedido {

    ItemPedido inserir(Long pedidoId, ItemPedido item);

    Optional<ItemPedido> buscarPorId(Long id);

    List<ItemPedido> listarPorPedido(Long pedidoId);

    void atualizar(ItemPedido item);

    void remover(Long id);
}