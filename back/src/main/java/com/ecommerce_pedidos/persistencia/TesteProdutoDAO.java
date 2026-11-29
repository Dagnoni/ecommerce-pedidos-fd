package com.ecommerce_pedidos.persistencia;

import com.ecommerce_pedidos.modelo.Produto;

public class TesteProdutoDAO {

    public static void main(String[] args) {

        ProdutoDAO dao = new ProdutoDAO();

        Long id = 1L;

        Produto produto = dao.buscarPorId(id).orElseThrow();

        System.out.println("STATUS INICIAL");
        System.out.println("Ativo: " + produto.isAtivo());

        dao.inativar(id);

        produto = dao.buscarPorId(id).orElseThrow();

        System.out.println("--------------------------");
        System.out.println("APÓS INATIVAR");
        System.out.println("Ativo: " + produto.isAtivo());

        dao.reativar(id);

        produto = dao.buscarPorId(id).orElseThrow();

        System.out.println("--------------------------");
        System.out.println("APÓS REATIVAR");
        System.out.println("Ativo: " + produto.isAtivo());

        dao.remover(id);

        produto = dao.buscarPorId(id).orElseThrow();

        System.out.println("--------------------------");
        System.out.println("APÓS REMOVER");
        System.out.println("Ativo: " + produto.isAtivo());

        System.out.println("Produto continua no banco: "
                + dao.buscarPorId(id).isPresent());

        // Restaura o produto para os próximos testes.
        dao.reativar(id);
    }
}