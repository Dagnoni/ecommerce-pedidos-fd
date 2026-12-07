package com.ecommerce_pedidos.api;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.service.ContaService;
import com.ecommerce_pedidos.service.SessaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ContaController {

    public record CadastroRequisicao(
            @NotBlank(message = "Informe o nome.") @Size(max = 150, message = "Nome muito longo.") String nome,
            @NotNull(message = "Informe o CPF.") @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos.") String cpf,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 150, message = "E-mail muito longo.") String email,
            @Size(max = 20, message = "Telefone muito longo.") String telefone,
            @Size(max = 150, message = "Rua muito longa.") String rua,
            @Size(max = 100, message = "Bairro muito longo.") String bairro,
            Integer numeroCasa,
            @Size(max = 100, message = "Cidade muito longa.") String cidade,
            @Size(max = 50, message = "Estado muito longo.") String estado,
            @Size(max = 100, message = "País muito longo.") String paisNacao,
            @NotNull(message = "Informe a senha.") @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.") String senha) {
    }

    public record LoginRequisicao(
            @NotBlank(message = "Informe o e-mail.") String email,
            @NotBlank(message = "Informe a senha.") String senha) {
    }

    // nunca devolve CPF nem o hash da senha
    public record UsuarioResposta(Long id, String nome, String email, String perfil, String token) {
        static UsuarioResposta de(Cliente c, String token) {
            return new UsuarioResposta(c.getId(), c.getNome(), c.getEmail(), c.getPerfil(), token);
        }
    }

    private final ContaService contas;

    private final SessaoService sessoes;

    public ContaController(ContaService contas, SessaoService sessoes) {
        this.contas = contas;
        this.sessoes = sessoes;
    }

    @PostMapping("/clientes")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResposta cadastrar(@Valid @RequestBody CadastroRequisicao dados) {
        Cliente cliente = new Cliente(dados.nome(), dados.cpf(), dados.email(), dados.telefone(),
                dados.rua(), dados.bairro(), dados.numeroCasa(), dados.cidade(),
                dados.estado(), dados.paisNacao());
        return UsuarioResposta.de(contas.cadastrar(cliente, dados.senha()), null);
    }

    @PostMapping("/login")
    public UsuarioResposta entrar(@Valid @RequestBody LoginRequisicao dados) {
        Cliente cliente = contas.autenticar(dados.email(), dados.senha());
        return UsuarioResposta.de(cliente, sessoes.abrir(cliente));
    }
}
