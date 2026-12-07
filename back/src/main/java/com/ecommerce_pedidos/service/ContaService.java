package com.ecommerce_pedidos.service;

import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import com.ecommerce_pedidos.excecao.CredenciaisInvalidasException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Cadastro com senha e login. A senha é gravada somente como hash BCrypt. */
@Service
@Transactional(readOnly = true)
public class ContaService {

    private final RepositorioCliente clientes;
    private final BCryptPasswordEncoder codificador = new BCryptPasswordEncoder();

    public ContaService(RepositorioCliente clientes) {
        this.clientes = clientes;
    }

    @Transactional
    public Cliente cadastrar(Cliente cliente, String senha) {
        if (senha.isBlank() || senha.length() < 6 || excedeLimite(senha)) {
            throw new IllegalArgumentException("A senha precisa de pelo menos 6 caracteres e no máximo 72 bytes.");
        }
        if (clientes.existsByDocumento(cliente.getCpf())) {
            throw new IllegalStateException("Já existe uma conta com este CPF.");
        }
        if (clientes.findFirstByEmailOrderById(cliente.getEmail()).isPresent()) {
            throw new IllegalStateException("Já existe uma conta com este e-mail.");
        }
        cliente.setSenhaHash(codificador.encode(senha));
        return clientes.saveAndFlush(cliente);
    }

    public Cliente autenticar(String email, String senha) {
        if (excedeLimite(senha)) {
            throw new CredenciaisInvalidasException();
        }
        return clientes.findFirstByEmailOrderById(Cliente.normalizarEmail(email))
                .filter(c -> c.getSenhaHash() != null && codificador.matches(senha, c.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
    }

    @Transactional
    public Cliente atualizar(Long id, Consumer<Cliente> alteracoes) {
        Cliente cliente = clientes.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado."));
        alteracoes.accept(cliente);
        if (clientes.existeOutroComEmail(cliente.getEmail(), id)) {
            throw new IllegalStateException("Já existe uma conta com este e-mail.");
        }
        return clientes.saveAndFlush(cliente);
    }

    private static boolean excedeLimite(String senha) {
        return senha.getBytes(StandardCharsets.UTF_8).length > 72;
    }
}
