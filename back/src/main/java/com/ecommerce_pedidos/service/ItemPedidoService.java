package com.ecommerce_pedidos.service;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.modelo.ItemPedido;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.persistencia.RepositorioItemPedido;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import static com.ecommerce_pedidos.service.ValidacaoPersistencia.exigirDado;
import static com.ecommerce_pedidos.service.ValidacaoPersistencia.idValido;

@Service
@Transactional(readOnly = true)
public class ItemPedidoService {
    private final RepositorioItemPedido itens;
    private final PedidoService pedidos;

    public ItemPedidoService(RepositorioItemPedido itens, PedidoService pedidos) {
        this.itens = itens;
        this.pedidos = pedidos;
    }

    @Transactional
    public ItemPedido inserir(Long pedidoId, ItemPedido item) {
        exigirDado(item, "Item não pode ser nulo.");
        if (item.getId() != null) {
            throw new IllegalArgumentException("Item já possui um ID.");
        }
        idValido(item.getProduto().getId());
        Pedido pedido = pedidos.buscarAbertoParaEscrita(pedidoId);
        pedido.incluirItem(item);
        try {
            return itens.saveAndFlush(item);
        } catch (DataAccessException e) {
            throw new RepositorioException("Falha ao inserir item do pedido.", e);
        }
    }

    public Optional<ItemPedido> buscarPorId(Long id) {
        return itens.findComProdutoById(idValido(id));
    }

    public List<ItemPedido> listarPorPedido(Long pedidoId) {
        return itens.findByPedidoIdOrderById(idValido(pedidoId));
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void atualizar(ItemPedido item) {
        exigirDado(item, "Item não pode ser nulo.");
        idValido(item.getProduto().getId());
        Pedido pedido = buscarPedidoAberto(item.getId());
        localizarItem(pedido, item.getId()).atualizarDados(item);
        try {
            itens.flush();
        } catch (DataAccessException e) {
            throw new RepositorioException("Falha ao atualizar item do pedido.", e);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void remover(Long id) {
        Pedido pedido = buscarPedidoAberto(id);
        pedido.removerItem(localizarItem(pedido, id));
    }

    private Pedido buscarPedidoAberto(Long id) {
        Long pedidoId = itens.buscarPedidoId(idValido(id)).orElseThrow(
                () -> new RepositorioException("Item não encontrado."));
        return pedidos.buscarAbertoParaEscrita(pedidoId);
    }

    private ItemPedido localizarItem(Pedido pedido, Long id) {
        return pedido.getItens().stream().filter(item -> id.equals(item.getId()))
                .findFirst().orElseThrow(() -> new RepositorioException("Item não encontrado."));
    }
}
