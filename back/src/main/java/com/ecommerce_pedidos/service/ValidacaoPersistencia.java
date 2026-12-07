package com.ecommerce_pedidos.service;

import org.springframework.lang.NonNull;

final class ValidacaoPersistencia {

    private ValidacaoPersistencia() {
    }

    @NonNull
    static Long idValido(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("O ID deve ser válido.");
        }
        return id;
    }

    static void exigirDado(Object dado, String mensagem) {
        if (dado == null) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
