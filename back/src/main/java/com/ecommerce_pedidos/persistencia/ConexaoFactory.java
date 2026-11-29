package com.ecommerce_pedidos.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoFactory {

    public static Connection abrir() throws SQLException {

        Properties propriedades = new Properties();

        try (InputStream arquivo = ConexaoFactory.class
                .getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (arquivo == null) {
                throw new SQLException(
                        "Arquivo database.properties não encontrado.");
            }

            propriedades.load(arquivo);

        } catch (IOException e) {
            throw new SQLException(
                    "Erro ao carregar as configurações do banco.", e);
        }

        return DriverManager.getConnection(
                propriedades.getProperty("db.url"),
                propriedades.getProperty("db.user"),
                propriedades.getProperty("db.password")
        );
    }
}