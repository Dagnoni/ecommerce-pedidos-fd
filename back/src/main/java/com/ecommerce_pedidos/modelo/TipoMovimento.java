package com.ecommerce_pedidos.modelo;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum TipoMovimento {
    /** saída com receita */
    @JsonProperty("venda") VENDA,
    /** saída sem receita (perda, brinde, avaria) */
    @JsonProperty("baixa") BAIXA,
    /** reposição de estoque */
    @JsonProperty("entrada") ENTRADA
}
