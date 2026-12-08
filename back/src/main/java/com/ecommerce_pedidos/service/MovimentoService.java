package com.ecommerce_pedidos.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.ItemPedido;
import com.ecommerce_pedidos.modelo.Movimento;
import com.ecommerce_pedidos.modelo.Pedido;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.modelo.SituacaoDoPedido;
import com.ecommerce_pedidos.modelo.TipoMovimento;
import com.ecommerce_pedidos.persistencia.RepositorioMovimento;
import com.ecommerce_pedidos.persistencia.RepositorioItemPedido;
import com.ecommerce_pedidos.persistencia.RepositorioPedido;
import com.ecommerce_pedidos.persistencia.RepositorioProduto;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MovimentoService {

    /** Linha do extrato: venda de um pedido pago ou movimentação registrada à mão. */
    public record Linha(long id, Long pedidoId, LocalDate data, TipoMovimento tipo, Long produtoId,
                        String produtoNome, String categoria, int quantidade,
                        BigDecimal valorUnitario, String motivo) {
    }

    private final RepositorioMovimento movimentos;
    private final RepositorioPedido pedidos;
    private final RepositorioProduto produtos;
    private final RepositorioItemPedido itens;

    public MovimentoService(RepositorioMovimento movimentos, RepositorioPedido pedidos,
                            RepositorioProduto produtos, RepositorioItemPedido itens) {
        this.movimentos = movimentos;
        this.pedidos = pedidos;
        this.produtos = produtos;
        this.itens = itens;
    }

    // ids pares = movimentações; ímpares = itens de pedidos (as duas tabelas têm ids próprios)
    public List<Linha> listar() {
        List<Linha> linhas = new ArrayList<>();
        for (Pedido pedido : pedidos.findBySituacaoOrderById(SituacaoDoPedido.PAGO)) {
            for (ItemPedido item : pedido.getItens()) {
                linhas.add(linhaVenda(item));
            }
        }
        for (Movimento m : movimentos.findAllByOrderById()) {
            linhas.add(linha(m));
        }
        return linhas;
    }

    public Optional<Linha> buscar(long id) {
        if (id <= 0) {
            return Optional.empty();
        }
        if (id % 2 == 0) {
            return movimentos.findById(id / 2).map(this::linha);
        }
        return itens.findComProdutoById(id / 2)
                .filter(item -> item.getPedido().getSituacao() == SituacaoDoPedido.PAGO)
                .map(this::linhaVenda);
    }

    @Transactional(rollbackFor = EstoqueInsuficienteException.class)
    public Linha registrar(TipoMovimento tipo, Long produtoId, int quantidade, LocalDate data, String motivo)
            throws EstoqueInsuficienteException {
        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data não pode ser no futuro.");
        }
        Produto produto = produtos.buscarParaEscrita(produtoId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
        if (tipo == TipoMovimento.ENTRADA) {
            if (quantidade > Integer.MAX_VALUE - produto.getQuantidadeEmEstoque()) {
                throw new IllegalStateException("O estoque excederia o limite permitido.");
            }
            produto.setQuantidadeEmEstoque(produto.getQuantidadeEmEstoque() + quantidade);
        } else {
            produto.baixarEstoque(quantidade);
        }
        return linha(movimentos.save(new Movimento(produto, data, tipo, quantidade, motivo)));
    }

    private Linha linhaVenda(ItemPedido item) {
        Pedido pedido = item.getPedido();
        return linha(item.getId() * 2 + 1, pedido.getId(), pedido.getData(), TipoMovimento.VENDA,
                item.getProduto(), item.getQuantidade(), item.getPrecoPraticado(), null);
    }

    private Linha linha(Movimento m) {
        return linha(m.getId() * 2, m.getPedidoRef(), m.getData(), m.getTipo(), m.getProduto(),
                m.getQuantidade(), m.getValorUnitario(), m.getMotivo());
    }

    private Linha linha(long id, Long pedidoId, LocalDate data, TipoMovimento tipo, Produto p,
                        int quantidade, BigDecimal valor, String motivo) {
        return new Linha(id, pedidoId, data, tipo, p.getId(), p.getNome(),
                p.getCategoria() == null ? "Outros" : p.getCategoria(), quantidade, valor, motivo);
    }
}
