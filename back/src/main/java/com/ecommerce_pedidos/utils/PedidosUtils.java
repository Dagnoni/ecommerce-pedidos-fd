package com.ecommerce_pedidos.utils;

import java.time.LocalDate;
import java.util.Random;

/**
 * Cálculos e formatações de apoio ao módulo de pedidos.
 * Classe utilitária: todos os métodos são estáticos.
 */
public class PedidosUtils {

    private static final double VALOR_POR_QUILO = 7.50;
    private static final double FRETE_MINIMO = 15.00;
    private static final double TAXA_DESCONTO = 0.10;
    private static final double DESCONTO_MAXIMO = 50.00;
    private static final double VALOR_FRETE_GRATIS = 300.00;

    private PedidosUtils() {
        // Classe utilitária não deve ser instanciada.
    }

    // Gera o número do pedido utilizando o ano atual.

    public static String gerarNumeroDoPedido() {

        Random sorteio = new Random();

        int sequencial = sorteio.nextInt(100000);
        int ano = LocalDate.now().getYear();

        return String.format("PED-%d-%05d", ano, sequencial);
    }

    // Calcula o subtotal dos produtos.

    public static double calcularSubtotal(double[] precos, int[] quantidades) {

        double subtotal = 0;

        for (int i = 0; i < precos.length; i++) {
            subtotal += precos[i] * quantidades[i];
        }

        return subtotal;
    }

    // Calcula o frete conforme o peso e o subtotal.

    public static double calcularFrete(double pesoEmQuilos, double subtotal) {

        if (subtotal >= VALOR_FRETE_GRATIS) {
            return 0.0;
        }

        double quilosCobrados = Math.ceil(pesoEmQuilos);
        double freteCalculado = quilosCobrados * VALOR_POR_QUILO;

        return Math.max(freteCalculado, FRETE_MINIMO);
    }

    // Calcula o desconto respeitando o limite máximo.

    public static double calcularDesconto(double valorDoPedido) {

        double desconto = valorDoPedido * TAXA_DESCONTO;

        return Math.min(desconto, DESCONTO_MAXIMO);
    }

    // Normaliza o nome do produto.

    private static String normalizarNome(String nomeDigitado) {

        if (nomeDigitado == null || nomeDigitado.isBlank()) {
            return "NAO INFORMADO";
        }

        return nomeDigitado.trim().toUpperCase();
    }

    // Formata uma linha do recibo.

    public static String formatarLinhaDoRecibo(
            String produto, double preco, int quantidade) {

        return String.format(
                "%-20s R$ %8.2f | %3d",
                normalizarNome(produto),
                preco,
                quantidade);
    }

    // Monta o recibo completo.

    public static String montarRecibo(
            String[] produtos,
            double[] precos,
            int[] quantidades) {

        StringBuilder recibo = new StringBuilder();

        recibo.append("=== RECIBO DO PEDIDO ===")
                .append(System.lineSeparator());

        recibo.append(String.format(
                "%-20s R$ %8s | %3s",
                "PRODUTO",
                "PRECO",
                "QTD"))
                .append(System.lineSeparator());

        recibo.append("-----------------------------------------------")
                .append(System.lineSeparator());

        for (int i = 0; i < produtos.length; i++) {

            recibo.append(formatarLinhaDoRecibo(
                    produtos[i],
                    precos[i],
                    quantidades[i]))
                    .append(System.lineSeparator());
        }

        return recibo.toString();
    }
}