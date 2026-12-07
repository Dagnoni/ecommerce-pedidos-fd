package com.ecommerce_pedidos.api;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.service.ProdutoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    public record ProdutoResposta(Long id, String nome, String categoria, BigDecimal preco,
                                  String descricaoCurta, String descricao, List<String> cores,
                                  List<String> armazenamentos, String imagem, Integer estoque) {

        static ProdutoResposta de(Produto p) {
            return new ProdutoResposta(p.getId(), p.getNome(),
                    p.getCategoria() == null ? "Outros" : p.getCategoria(), p.getPreco(),
                    texto(p.getDescricaoCurta()), texto(p.getDescricao()), lista(p.getCores()),
                    lista(p.getArmazenamentos()), texto(p.getImagem()), p.getQuantidadeEmEstoque());
        }

        private static String texto(String valor) {
            return valor == null ? "" : valor;
        }

        private static List<String> lista(String valores) {
            return Arrays.stream(texto(valores).split(","))
                    .map(String::trim).filter(v -> !v.isEmpty()).toList();
        }
    }

    private final ProdutoService produtos;

    public ProdutoController(ProdutoService produtos) {
        this.produtos = produtos;
    }

    @GetMapping
    public List<ProdutoResposta> listar() {
        return produtos.listarAtivos().stream()
                .sorted(Comparator.comparing(Produto::getId))
                .map(ProdutoResposta::de)
                .toList();
    }

    @GetMapping("/{id}")
    public ProdutoResposta buscar(@PathVariable Long id) {
        return produtos.buscarPorId(id)
                .filter(Produto::isAtivo)
                .map(ProdutoResposta::de)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado."));
    }
}
