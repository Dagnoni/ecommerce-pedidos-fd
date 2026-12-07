package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface RepositorioPedido extends JpaRepository<Pedido, Long> {
    boolean existsByClienteId(Long clienteId);

    @EntityGraph(attributePaths = {"cliente", "itens.produto"})
    Optional<Pedido> findComItensById(Long id);

    @EntityGraph(attributePaths = {"cliente", "itens.produto"})
    List<Pedido> findAllByOrderById();

    @EntityGraph(attributePaths = {"cliente", "itens.produto"})
    List<Pedido> findByClienteIdOrderById(Long clienteId);

    @EntityGraph(attributePaths = {"cliente", "itens.produto"})
    List<Pedido> findBySituacaoOrderById(SituacaoDoPedido situacao);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Pedido p where p.id = :id")
    Optional<Pedido> buscarParaEscrita(Long id);
}
