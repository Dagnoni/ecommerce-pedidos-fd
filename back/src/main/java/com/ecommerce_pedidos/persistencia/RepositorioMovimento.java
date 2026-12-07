package com.ecommerce_pedidos.persistencia;

import java.util.List;
import com.ecommerce_pedidos.modelo.Movimento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositorioMovimento extends JpaRepository<Movimento, Long> {
    @EntityGraph(attributePaths = "produto")
    List<Movimento> findAllByOrderById();
}
