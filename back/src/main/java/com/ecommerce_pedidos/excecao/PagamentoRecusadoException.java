package com.ecommerce_pedidos.excecao;

public class PagamentoRecusadoException extends ECommerceException {

    public PagamentoRecusadoException(String formaPagamento, String motivo) {
        this(formaPagamento, motivo, null);
    }

    public PagamentoRecusadoException(
            String formaPagamento, String motivo, Throwable causa) {

        super(
            "Pagamento por " + formaPagamento + " recusado: " + motivo,
            motivo,
            causa
        );
    }
}