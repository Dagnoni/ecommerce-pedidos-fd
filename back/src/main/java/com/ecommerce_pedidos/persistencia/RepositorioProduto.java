package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;
import com.ecommerce_pedidos.modelo.Produto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface RepositorioProduto extends JpaRepository<Produto, Long> {
    List<Produto> findByAtivoTrue();

    boolean existsByCodigo(String codigo);

    List<Produto> findByNomeContaining(String nome);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.id = :id")
    Optional<Produto> buscarParaEscrita(Long id);
}
