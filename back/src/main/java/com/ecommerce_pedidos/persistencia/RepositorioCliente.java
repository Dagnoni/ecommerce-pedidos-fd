package com.ecommerce_pedidos.persistencia;

import java.util.Optional;
import com.ecommerce_pedidos.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioCliente extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findFirstByEmailOrderById(String email);

    boolean existsByDocumento(String documento);
}
