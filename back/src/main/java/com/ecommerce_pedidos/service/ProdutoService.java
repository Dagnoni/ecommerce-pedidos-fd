package com.ecommerce_pedidos.service;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.excecao.RepositorioException;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.persistencia.RepositorioProduto;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.ecommerce_pedidos.service.ValidacaoPersistencia.exigirDado;
import static com.ecommerce_pedidos.service.ValidacaoPersistencia.idValido;

@Service
@Transactional(readOnly = true)
public class ProdutoService {
    private final RepositorioProduto produtos;

    public ProdutoService(RepositorioProduto produtos) {
        this.produtos = produtos;
    }

    @Transactional
    public Produto salvar(Produto produto) {
        exigirDado(produto, "Produto não pode ser nulo.");
        try {
            if (produto.getId() != null) {
                Produto atual = buscarParaEscrita(produto.getId());
                atual.setNome(produto.getNome());
                atual.setDescricao(produto.getDescricao());
                atual.setCategoria(produto.getCategoria());
                atual.setDescricaoCurta(produto.getDescricaoCurta());
                atual.setImagem(produto.getImagem());
                atual.setCores(produto.getCores());
                atual.setArmazenamentos(produto.getArmazenamentos());
                atual.setPreco(produto.getPreco());
                atual.setQuantidadeEmEstoque(produto.getQuantidadeEmEstoque());
                if (produto.isAtivo()) {
                    atual.ativar();
                } else {
                    atual.desativar();
                }
                produtos.flush();
                return atual;
            }
            return produtos.saveAndFlush(produto);
        } catch (DataAccessException e) {
            throw new RepositorioException("Falha ao salvar produto.", e);
        }
    }

    public boolean existeCodigo(String codigo) {
        return produtos.existsByCodigo(codigo.trim());
    }

    public Optional<Produto> buscarPorId(Long id) {
        return produtos.findById(idValido(id));
    }

    public List<Produto> listarTodos() {
        return produtos.findAll();
    }

    public List<Produto> listarAtivos() {
        return produtos.findByAtivoTrue();
    }

    public List<Produto> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        return produtos.findByNomeContaining(nome.trim());
    }

    @Transactional
    public void inativar(Long id) {
        buscarParaEscrita(id).desativar();
    }

    @Transactional
    public void reativar(Long id) {
        buscarParaEscrita(id).ativar();
    }

    @Transactional
    public void remover(Long id) {
        inativar(id);
    }

    private Produto buscarParaEscrita(Long id) {
        return produtos.buscarParaEscrita(idValido(id)).orElseThrow(
                () -> new RepositorioException("Produto não encontrado."));
    }
}
