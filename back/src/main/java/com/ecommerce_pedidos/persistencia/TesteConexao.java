package com.ecommerce_pedidos.persistencia;

import java.sql.Connection;
import java.sql.SQLException;

public class TesteConexao {

    public static void main(String[] args) {

        try (Connection conexao = ConexaoFactory.abrir()) {

            System.out.println("Conexão realizada com sucesso!");
            System.out.println("Banco de dados: " + conexao.getCatalog());

        } catch (SQLException e) {

            System.out.println("Erro ao conectar com o banco.");
            System.out.println(e.getMessage());
        }
    }
}