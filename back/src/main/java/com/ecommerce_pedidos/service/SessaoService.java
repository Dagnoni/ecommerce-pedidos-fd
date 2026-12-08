package com.ecommerce_pedidos.service;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Tokens de login guardados em memória: valem por 8 horas e deixam de valer
 * quando o back reinicia. O perfil é lido do banco a cada verificação.
 */
@Service
public class SessaoService {

    private static final Duration VALIDADE = Duration.ofHours(8);

    private record Sessao(Long clienteId, Instant expira) {
    }

    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();
    private final SecureRandom sorteio = new SecureRandom();
    private final RepositorioCliente clientes;
    private final Clock relogio;

    @Autowired
    public SessaoService(RepositorioCliente clientes) {
        this(clientes, Clock.systemUTC());
    }

    SessaoService(RepositorioCliente clientes, Clock relogio) {
        this.clientes = clientes;
        this.relogio = relogio;
    }

    public String abrir(Cliente cliente) {
        Instant agora = relogio.instant();
        sessoes.values().removeIf(s -> !s.expira().isAfter(agora));
        byte[] bytes = new byte[32];
        sorteio.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessoes.put(token, new Sessao(cliente.getId(), agora.plus(VALIDADE)));
        return token;
    }

    public Optional<Cliente> usuarioDo(String token) {
        Sessao sessao = sessoes.get(token);
        if (sessao == null) {
            return Optional.empty();
        }
        if (!sessao.expira().isAfter(relogio.instant())) {
            sessoes.remove(token, sessao);
            return Optional.empty();
        }
        return clientes.findById(sessao.clienteId());
    }

    public void encerrar(String token) {
        sessoes.remove(token);
    }
}
