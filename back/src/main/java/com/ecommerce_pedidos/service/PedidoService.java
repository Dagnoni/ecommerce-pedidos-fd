package com.ecommerce_pedidos.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.modelo.pagamento.ProcessadorPagamento;
import com.ecommerce_pedidos.modelo.ItemPedido;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.persistencia.RepositorioItemPedido;
import com.ecommerce_pedidos.persistencia.RepositorioPedido;
import com.ecommerce_pedidos.persistencia.RepositorioProduto;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.ecommerce_pedidos.service.ValidacaoPersistencia.exigirDado;
import static com.ecommerce_pedidos.service.ValidacaoPersistencia.idValido;

@Service
@Transactional(readOnly = true)
public class PedidoService {
    private final RepositorioPedido pedidos;
    private final RepositorioProduto produtos;
    private final RepositorioItemPedido itens;

    public PedidoService(RepositorioPedido pedidos, RepositorioProduto produtos,
                         RepositorioItemPedido itens) {
        this.pedidos = pedidos;
        this.produtos = produtos;
        this.itens = itens;
    }

    @Transactional
    public Pedido salvar(Pedido pedido) {
        exigirDado(pedido, "Pedido não pode ser nulo.");
        if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
            throw new IllegalStateException("Somente pedidos abertos podem ser salvos.");
        }

        boolean novo = pedido.getId() == null;
        List<ItemPedido> novosItens = pedido.getItens().stream()
                .filter(item -> item.getId() == null).toList();
        try {
            if (novo) {
                idValido(pedido.getCliente().getId());
                if (novosItens.size() != pedido.getItens().size()) {
                    throw new IllegalArgumentException("Item já possui um ID.");
                }
                novosItens.forEach(item -> idValido(item.getProduto().getId()));
                return pedidos.saveAndFlush(pedido);
            }

            Pedido atual = buscarAbertoParaEscrita(pedido.getId());
            List<ItemPedido> itensGerenciados = new ArrayList<>();
            for (ItemPedido item : novosItens) {
                idValido(item.getProduto().getId());
                ItemPedido novoItem = new ItemPedido(
                        item.getProduto(), item.getQuantidade(), item.getPrecoPraticado());
                atual.incluirItem(novoItem);
                itensGerenciados.add(novoItem);
            }
            pedidos.flush();
            for (int i = 0; i < novosItens.size(); i++) {
                novosItens.get(i).setId(itensGerenciados.get(i).getId());
            }
            return pedido;
        } catch (DataAccessException | IllegalArgumentException e) {
            if (novo) {
                pedido.setId(null);
                novosItens.forEach(item -> item.setId(null));
            }
            throw new RepositorioException("Falha ao salvar pedido e seus itens.", e);
        }
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidos.findComItensById(idValido(id));
    }

    public List<Pedido> listarTodos() {
        return pedidos.findAllByOrderById();
    }

    public List<Pedido> listarPorCliente(Long id) {
        return pedidos.findByClienteIdOrderById(idValido(id));
    }

    public List<Pedido> listarPorSituacao(SituacaoDoPedido situacao) {
        exigirDado(situacao, "A situação do pedido é obrigatória.");
        return pedidos.findBySituacaoOrderById(situacao);
    }

    @Transactional
    public void remover(Long id) {
        pedidos.delete(Objects.requireNonNull(buscarAbertoParaEscrita(id)));
    }

    @Transactional(rollbackFor = EstoqueInsuficienteException.class)
    public boolean finalizarPedido(Long id, ProcessadorPagamento processador)
            throws EstoqueInsuficienteException {
        idValido(id);
        exigirDado(processador, "Forma de pagamento é obrigatória.");
        try {
            Pedido pedido = buscarParaEscrita(id);
            if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
                throw new IllegalStateException("Somente pedidos abertos podem ser pagos.");
            }
            // Todos os pagamentos adquirem os bloqueios de produto na mesma ordem.
            for (Long produtoId : itens.buscarProdutosEmOrdem(id)) {
                produtos.buscarParaEscrita(produtoId).orElseThrow(
                        () -> new RepositorioException("Produto não encontrado."));
            }
            boolean aprovado = pedido.pagar(processador);
            if (aprovado) {
                pedidos.flush();
            }
            return aprovado;
        } catch (RuntimeException e) {
            throw new RepositorioException("Falha ao finalizar pedido.", e);
        }
    }

    Pedido buscarAbertoParaEscrita(Long id) {
        Pedido pedido = buscarParaEscrita(id);
        if (pedido.getSituacao() != SituacaoDoPedido.ABERTO) {
            throw new RepositorioException("Pedido inexistente ou não está aberto.");
        }
        return pedido;
    }

    private Pedido buscarParaEscrita(Long id) {
        return pedidos.buscarParaEscrita(idValido(id)).orElseThrow(
                () -> new RepositorioException("Pedido inexistente ou não está aberto."));
    }
}
