package com.ecommerce_pedidos.utils;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class PedidosUtilsTest {

    // ---------- Subtotal ----------

    @Test
    @DisplayName("Deve somar preço x quantidade de cada linha")
    void deveCalcularSubtotal() {

        double subtotal = PedidosUtils.calcularSubtotal(
                new double[] {10.0, 2.5},
                new int[] {3, 4});

        assertEquals(40.0, subtotal, 0.0001);
    }

    @Test
    @DisplayName("Subtotal sem linhas é zero")
    void subtotalSemLinhasEZero() {

        assertEquals(
                0.0,
                PedidosUtils.calcularSubtotal(
                        new double[0], new int[0]),
                0.0001);
    }

    // ---------- Frete ----------

    @Test
    @DisplayName("Deve respeitar o valor mínimo do frete")
    void deveRespeitarFreteMinimo() {

        assertEquals(
                15.00,
                PedidosUtils.calcularFrete(0.4, 100.00),
                0.01);
    }

    @Test
    @DisplayName("Deve arredondar o peso para cima")
    void deveArredondarPesoParaCima() {

        assertEquals(
                22.50,
                PedidosUtils.calcularFrete(2.3, 150.00),
                0.01);
    }

    @Test
    @DisplayName("Deve aplicar frete grátis")
    void deveAplicarFreteGratis() {

        assertEquals(
                0.00,
                PedidosUtils.calcularFrete(5.0, 300.00),
                0.01);
    }

    // ---------- Desconto ----------

    @Test
    @DisplayName("Deve calcular desconto de dez por cento")
    void deveCalcularDesconto() {

        assertEquals(
                20.00,
                PedidosUtils.calcularDesconto(200.00),
                0.01);
    }

    @Test
    @DisplayName("Deve respeitar o limite máximo de desconto")
    void deveRespeitarLimiteDesconto() {

        assertEquals(
                50.00,
                PedidosUtils.calcularDesconto(900.00),
                0.01);
    }

    // ---------- Número do pedido ----------

    @Test
    @DisplayName("Deve gerar número com o ano atual")
    void deveGerarNumeroDoPedido() {

        String numero = PedidosUtils.gerarNumeroDoPedido();

        int ano = LocalDate.now().getYear();

        assertTrue(numero.matches("PED-" + ano + "-\\d{5}"));
    }

    // ---------- Formatação ----------

    @Test
    @DisplayName("Deve formatar corretamente a linha do recibo")
    void deveFormatarLinhaDoRecibo() {

        String linha = PedidosUtils.formatarLinhaDoRecibo(
                "Notebook", 3000.00, 2);

        String esperado = String.format(
                "%-20s R$ %8.2f | %3d",
                "NOTEBOOK", 3000.00, 2);

        assertEquals(esperado, linha);
    }

    @Test
    @DisplayName("Deve normalizar o nome do produto")
    void deveNormalizarNomeDoProduto() {

        String linha = PedidosUtils.formatarLinhaDoRecibo(
                "  FuRaDeIra  ", 150.00, 1);

        assertTrue(linha.startsWith("FURADEIRA"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("Deve tratar nome do produto não informado")
    void deveTratarNomeNaoInformado(String nome) {

        String linha = PedidosUtils.formatarLinhaDoRecibo(
                nome, 150.00, 1);

        assertTrue(linha.startsWith("NAO INFORMADO"));
    }

    // ---------- Recibo ----------

    @Test
    @DisplayName("Deve montar recibo com todos os produtos")
    void deveMontarReciboCompleto() {

        String[] produtos = {"Notebook", "Mouse"};
        double[] precos = {3000.00, 50.00};
        int[] quantidades = {1, 2};

        String recibo = PedidosUtils.montarRecibo(
                produtos, precos, quantidades);

        assertAll(
                () -> assertTrue(
                        recibo.contains("=== RECIBO DO PEDIDO ===")),

                () -> assertTrue(recibo.contains("PRODUTO")),

                () -> assertTrue(recibo.contains("PRECO")),

                () -> assertTrue(recibo.contains("QTD")),

                () -> assertTrue(recibo.contains(
                        PedidosUtils.formatarLinhaDoRecibo(
                                "Notebook", 3000.00, 1))),

                () -> assertTrue(recibo.contains(
                        PedidosUtils.formatarLinhaDoRecibo(
                                "Mouse", 50.00, 2)))
        );
    }

    @Test
    @DisplayName("Deve montar recibo vazio sem apresentar erros")
    void deveMontarReciboVazio() {

        String recibo = PedidosUtils.montarRecibo(
                new String[0],
                new double[0],
                new int[0]);

        assertAll(
                () -> assertTrue(
                        recibo.contains("=== RECIBO DO PEDIDO ===")),

                () -> assertEquals(3, recibo.lines().count())
        );
    }
}