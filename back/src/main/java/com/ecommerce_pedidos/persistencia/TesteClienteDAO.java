package com.ecommerce_pedidos.persistencia;

import com.ecommerce_pedidos.modelo.Cliente;

public class TesteClienteDAO {

    public static void main(String[] args) {

        ClienteDAO dao = new ClienteDAO();

        Cliente cliente = new Cliente(
                "Cliente Temporário",
                "98765432100",
                "temporario@exemplo.com",
                "11988880000",
                "Rua de Teste",
                "Centro",
                200,
                "São Carlos",
                "SP",
                "Brasil"
        );

        dao.inserir(cliente);

        Long id = cliente.getId();

        System.out.println("Cliente cadastrado: " + id);

        dao.remover(id);

        if (dao.buscarPorId(id).isEmpty()) {
            System.out.println("Cliente excluído com sucesso!");
        } else {
            System.out.println("Falha na exclusão.");
        }

        System.out.println(
                "Total de clientes: " + dao.listarTodos().size());
    }
}