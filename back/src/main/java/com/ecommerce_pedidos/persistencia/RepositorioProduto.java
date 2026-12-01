package com.ecommerce_pedidos.persistencia;

import java.util.List;
import java.util.Optional;

import com.ecommerce_pedidos.modelo.Produto;

public interface RepositorioProduto {

    Produto salvar(Produto produto);

    Optional<Produto> buscarPorId(Long id);

    List<Produto> listarTodos();

    List<Produto> listarAtivos();

    List<Produto> buscarPorNome(String nome);

    void remover(Long id);

    void inativar(Long id);

    void reativar(Long id);
}