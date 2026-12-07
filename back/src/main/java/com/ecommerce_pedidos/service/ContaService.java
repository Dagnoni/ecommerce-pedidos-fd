package com.ecommerce_pedidos.service;

import com.ecommerce_pedidos.excecao.CredenciaisInvalidasException;
import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        return clientes.findFirstByEmailOrderById(email.trim())
                .filter(c -> c.getSenhaHash() != null && codificador.matches(senha, c.getSenhaHash()))
                .orElseThrow(CredenciaisInvalidasException::new);
    }
}
