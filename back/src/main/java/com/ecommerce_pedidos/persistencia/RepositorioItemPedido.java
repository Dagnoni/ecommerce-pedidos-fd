package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;
import com.ecommerce_pedidos.modelo.ItemPedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RepositorioItemPedido extends JpaRepository<ItemPedido, Long> {
    @EntityGraph(attributePaths = "produto")
    Optional<ItemPedido> findComProdutoById(Long id);

    @EntityGraph(attributePaths = "produto")
    List<ItemPedido> findByPedidoIdOrderById(Long pedidoId);

    @Query("select i.pedido.id from ItemPedido i where i.id = :id")
    Optional<Long> buscarPedidoId(Long id);

    @Query("select i.produto.id from ItemPedido i where i.pedido.id = :pedidoId order by i.produto.id")
    List<Long> buscarProdutosEmOrdem(Long pedidoId);
}
