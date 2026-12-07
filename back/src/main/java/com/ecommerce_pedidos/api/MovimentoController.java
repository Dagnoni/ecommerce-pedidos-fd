package com.ecommerce_pedidos.api;

import java.time.LocalDate;
import java.util.List;

import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.modelo.TipoMovimento;
import com.ecommerce_pedidos.service.MovimentoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Estoque e vendas. */
@RestController
@RequestMapping("/movimentos")
@SomenteAdmin
public class MovimentoController {

    public record MovimentoRequisicao(
            @NotNull(message = "Informe o tipo.") TipoMovimento tipo,
            @NotNull(message = "Escolha o produto.") @Positive(message = "Produto inválido.") Long produtoId,
            @NotNull(message = "Informe a quantidade.") @Positive(message = "A quantidade deve ser maior que zero.")
            @Max(value = 1_000_000, message = "Quantidade alta demais.") Integer quantidade,
            @NotNull(message = "Informe a data.") LocalDate data,
            @Size(max = 255, message = "Motivo muito longo.") String motivo) {
    }

    private final MovimentoService movimentos;

    public MovimentoController(MovimentoService movimentos) {
        this.movimentos = movimentos;
    }

    @GetMapping
    public List<MovimentoService.Linha> listar() {
        return movimentos.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MovimentoService.Linha registrar(@Valid @RequestBody MovimentoRequisicao dados)
            throws EstoqueInsuficienteException {
        return movimentos.registrar(dados.tipo(), dados.produtoId(), dados.quantidade(), dados.data(), dados.motivo());
    }
}
