package com.ecommerce_pedidos.persistencia;

import java.util.Optional;
import com.ecommerce_pedidos.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RepositorioCliente extends JpaRepository<Cliente, Long> {
    @Query(value = "select * from cliente where lower(trim(email)) = :email order by id limit 1",
            nativeQuery = true)
    Optional<Cliente> findFirstByEmailOrderById(String email);

    @Query("select count(c) > 0 from Cliente c where lower(trim(c.email)) = :email and c.id <> :id")
    boolean existeOutroComEmail(String email, Long id);

    boolean existsByDocumento(String documento);
}
