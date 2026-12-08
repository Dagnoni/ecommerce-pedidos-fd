package com.ecommerce_pedidos.api;

import java.math.BigDecimal;
import java.net.URI;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.service.ProdutoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ProdutoController {

    public record ProdutoResposta(Long id, String nome, String categoria, BigDecimal preco,
                                  String descricaoCurta, String descricao, List<String> cores,
                                  List<String> armazenamentos, String imagem, Integer estoque,
                                  String codigo, boolean ativo) {

        static ProdutoResposta de(Produto p) {
            return new ProdutoResposta(p.getId(), p.getNome(),
                    p.getCategoria() == null ? "Outros" : p.getCategoria(), p.getPreco(),
                    texto(p.getDescricaoCurta()), texto(p.getDescricao()), lista(p.getCores()),
                    lista(p.getArmazenamentos()), texto(p.getImagem()), p.getQuantidadeEmEstoque(),
                    p.getCodigo(), p.isAtivo());
        }

        private static String texto(String valor) {
            return valor == null ? "" : valor;
        }

        private static List<String> lista(String valores) {
            return Arrays.stream(texto(valores).split(","))
                    .map(String::trim).filter(v -> !v.isEmpty()).toList();
        }
    }

    public record ProdutoRequisicao(
            @NotBlank(message = "Informe o código do produto.") @Size(max = 50, message = "Código muito longo.") String codigo,
            @NotBlank(message = "Informe o nome.") @Size(max = 150, message = "Nome muito longo.") String nome,
            @Size(max = 50, message = "Categoria muito longa.") String categoria,
            @NotNull(message = "Informe o preço.") @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
            @Digits(integer = 10, fraction = 2, message = "Preço inválido.") BigDecimal preco,
            @PositiveOrZero(message = "O estoque não pode ser negativo.") Integer estoque,
            @Size(max = 150, message = "Descrição curta muito longa.") String descricaoCurta,
            @Size(max = 5000, message = "Descrição muito longa.") String descricao,
            List<String> cores,
            List<String> armazenamentos,
            @Size(max = 2_000_000, message = "Imagem grande demais.") String imagem) {
    }

    private final ProdutoService produtos;

    public ProdutoController(ProdutoService produtos) {
        this.produtos = produtos;
    }

    @GetMapping("/produtos")
    public List<ProdutoResposta> listar() {
        return produtos.listarAtivos().stream()
                .sorted(Comparator.comparing(Produto::getId))
                .map(ProdutoResposta::de)
                .toList();
    }

    @GetMapping("/produtos/{id}")
    public ProdutoResposta buscar(@PathVariable Long id) {
        return produtos.buscarPorId(id)
                .filter(Produto::isAtivo)
                .map(ProdutoResposta::de)
                .orElseThrow(ProdutoController::naoEncontrado);
    }

    /** Inclui os inativos, para o painel. */
    @SomenteAdmin
    @GetMapping("/admin/produtos")
    public List<ProdutoResposta> listarTodos() {
        return produtos.listarTodos().stream()
                .sorted(Comparator.comparing(Produto::getId))
                .map(ProdutoResposta::de)
                .toList();
    }

    @SomenteAdmin
    @PostMapping("/produtos")
    public ResponseEntity<ProdutoResposta> cadastrar(@Valid @RequestBody ProdutoRequisicao dados) {
        if (dados.estoque() == null) {
            throw new IllegalArgumentException("Informe o estoque.");
        }
        if (produtos.existeCodigo(dados.codigo())) {
            throw new IllegalStateException("Já existe um produto com este código.");
        }
        Produto salvo = produtos.salvar(produtoDe(dados, dados.estoque()));
        return ResponseEntity.created(URI.create("/produtos/" + salvo.getId())).body(ProdutoResposta.de(salvo));
    }

    @SomenteAdmin
    @PutMapping("/produtos/{id}")
    public ProdutoResposta atualizar(@PathVariable Long id, @Valid @RequestBody ProdutoRequisicao dados) {
        return ProdutoResposta.de(produtos.atualizarCatalogo(id, produtoDe(dados, 0)));
    }

    private static Produto produtoDe(ProdutoRequisicao dados, int estoque) {
        Produto produto = new Produto(dados.codigo(), dados.nome(), dados.preco(), estoque);
        produto.setCategoria(dados.categoria());
        produto.setDescricaoCurta(dados.descricaoCurta());
        produto.setDescricao(dados.descricao());
        produto.setCores(juntar(dados.cores()));
        produto.setArmazenamentos(juntar(dados.armazenamentos()));
        produto.setImagem(dados.imagem());
        return produto;
    }

    /** O produto não é apagado: fica inativo, para preservar o histórico de pedidos. */
    @SomenteAdmin
    @DeleteMapping("/produtos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        produtos.buscarPorId(id).orElseThrow(ProdutoController::naoEncontrado);
        produtos.inativar(id);
    }

    @SomenteAdmin
    @PostMapping("/produtos/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativar(@PathVariable Long id) {
        produtos.buscarPorId(id).orElseThrow(ProdutoController::naoEncontrado);
        produtos.reativar(id);
    }

    private static String juntar(List<String> valores) {
        if (valores == null) {
            return "";
        }
        String texto = valores.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).collect(Collectors.joining(","));
        if (texto.length() > 255) {
            throw new IllegalArgumentException("Lista de opções muito longa.");
        }
        return texto;
    }

    private static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Produto não encontrado.");
    }
}
