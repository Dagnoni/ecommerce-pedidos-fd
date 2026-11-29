package com.ecommerce_pedidos;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.ecommerce_pedidos.utils.App;

public class AppTest {

    @Test
    @DisplayName("Deve executar a aplicação sem apresentar falhas")
    void deveExecutarAplicacaoSemFalhas() {

        PrintStream saidaOriginal = System.out;

        ByteArrayOutputStream saidaCapturada =
                new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(saidaCapturada));

            assertDoesNotThrow(() -> App.main(new String[0]));

            String resultado = saidaCapturada.toString();

            assertAll(
                () -> assertTrue(resultado.contains("Laço polimórfico")),
                () -> assertTrue(resultado.contains("Fluxo do Pedido")),
                () -> assertTrue(resultado.contains("Testes funcionais")),
                () -> assertTrue(resultado.contains("Aguardando compensação")),
                () -> assertTrue(resultado.contains("Troco: R$ 50.00")),
                () -> assertTrue(resultado.contains("Situação: PAGO")),
                () -> assertTrue(resultado.contains("OK: recusou estoque insuficiente")),
                () -> assertTrue(resultado.contains("OK: recusou alteração de pedido pago")),
                () -> assertTrue(resultado.contains("OK: recusou valor divergente")),
                () -> assertFalse(resultado.contains("FALHOU"))
            );

        } finally {
            System.setOut(saidaOriginal);
        }
    }
}