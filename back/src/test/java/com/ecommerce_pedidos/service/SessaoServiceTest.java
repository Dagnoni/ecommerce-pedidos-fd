package com.ecommerce_pedidos.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessaoServiceTest {
    @Test
    void tokenExpiraAoCompletarOitoHoras() {
        var clientes = mock(RepositorioCliente.class);
        var relogio = mock(Clock.class);
        var instante = Instant.parse("2026-01-01T00:00:00Z");
        when(relogio.instant()).thenReturn(instante);
        var cliente = mock(Cliente.class);
        when(cliente.getId()).thenReturn(1L);
        when(clientes.findById(1L)).thenReturn(Optional.of(cliente));
        var sessoes = new SessaoService(clientes, relogio);
        String token = sessoes.abrir(cliente);

        when(relogio.instant()).thenReturn(instante.plus(Duration.ofHours(8)).minusMillis(1));
        assertEquals(Optional.of(cliente), sessoes.usuarioDo(token));
        when(relogio.instant()).thenReturn(instante.plus(Duration.ofHours(8)));
        assertTrue(sessoes.usuarioDo(token).isEmpty());
        verify(clientes, times(1)).findById(1L);
    }
}
