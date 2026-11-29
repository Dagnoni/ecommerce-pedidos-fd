package com.ecommerce_pedidos.persistencia;

import java.util.UUID;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;

public class TestePedidoDAO {

    public static void main(String[] args)
            throws EstoqueInsuficienteException {

        ClienteDAO clienteDAO = new ClienteDAO();
        ProdutoDAO produtoDAO = new ProdutoDAO();
        RepositorioPedido pedidoDAO = new PedidoDAO();

        Cliente cliente = clienteDAO.buscarPorId(1L)
                .orElseThrow();

        Produto produto = produtoDAO.buscarPorId(1L)
                .orElseThrow();

        Pedido pedido = new Pedido(
                "TESTE-" + UUID.randomUUID(), cliente);

        pedidoDAO.salvar(pedido);

        Long id = pedido.getId();

        System.out.println("PEDIDO CADASTRADO");
        System.out.println("ID: " + id);
        System.out.println("Itens: " + pedido.getItens().size());

        pedido.adicionarItem(produto, 2);

        pedidoDAO.salvar(pedido);

        Pedido atualizado = pedidoDAO.buscarPorId(id)
                .orElseThrow();

        System.out.println("--------------------------");
        System.out.println("PEDIDO ATUALIZADO");
        System.out.println("Itens: " + atualizado.getItens().size());
        System.out.println("Total: R$ "
                + atualizado.calcularValorTotal());

        pedidoDAO.remover(id);

        System.out.println("--------------------------");
        System.out.println("PEDIDO EXCLUÍDO");

        System.out.println("Pedido removido: "
                + pedidoDAO.buscarPorId(id).isEmpty());

        ItemPedidoDAO itemDAO = new ItemPedidoDAO();

        System.out.println("Itens removidos: "
                + itemDAO.listarPorPedido(id).isEmpty());
    }
}