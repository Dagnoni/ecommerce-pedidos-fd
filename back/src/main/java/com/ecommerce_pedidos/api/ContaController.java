package com.ecommerce_pedidos.api;

import java.net.URI;
import java.util.List;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.service.ContaService;
import com.ecommerce_pedidos.service.ClienteService;
import com.ecommerce_pedidos.service.SessaoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.br.CPF;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ContaController {

    public record CadastroRequisicao(
            @NotBlank(message = "Informe o nome.") @Size(max = 150, message = "Nome muito longo.") String nome,
            @NotNull(message = "Informe o CPF.") @Pattern(regexp = "\\d{11}", message = "O CPF deve ter 11 dígitos.")
            @CPF(message = "CPF inválido.") String cpf,
            @NotBlank(message = "Informe o e-mail.") @Email(message = "E-mail inválido.") @Size(max = 150, message = "E-mail muito longo.") String email,
            @Size(max = 20, message = "Telefone muito longo.") String telefone,
            @Size(max = 150, message = "Rua muito longa.") String rua,
            @Size(max = 100, message = "Bairro muito longo.") String bairro,
            Integer numeroCasa,
            @Size(max = 100, message = "Cidade muito longa.") String cidade,
            @Size(max = 50, message = "Estado muito longo.") String estado,
            @Size(max = 100, message = "País muito longo.") String paisNacao,
            @NotBlank(message = "Informe a senha.") @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres.") String senha) {
    }

    public record AtualizacaoRequisicao(
            @NotBlank @Size(max = 150) String nome,
            @NotBlank @Email @Size(max = 150) String email,
            @Size(max = 20) String telefone,
            @Size(max = 150) String rua,
            @Size(max = 100) String bairro,
            Integer numeroCasa,
            @Size(max = 100) String cidade,
            @Size(max = 50) String estado,
            @Size(max = 100) String paisNacao) {
    }

    public record ClienteResposta(Long id, String nome, String cpf, String email, String telefone,
                                  String rua, String bairro, Integer numeroCasa, String cidade,
                                  String estado, String paisNacao, String perfil) {
        static ClienteResposta de(Cliente c) {
            return new ClienteResposta(c.getId(), c.getNome(), c.getCpf(), c.getEmail(), c.getTelefone(),
                    c.getRua(), c.getBairro(), c.getNumeroCasa(), c.getCidade(), c.getEstado(),
                    c.getPaisNacao(), c.getPerfil());
        }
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
    private final ClienteService clientes;

    private final SessaoService sessoes;

    public ContaController(ContaService contas, SessaoService sessoes, ClienteService clientes) {
        this.contas = contas;
        this.sessoes = sessoes;
        this.clientes = clientes;
    }

    @PostMapping("/clientes")
    public ResponseEntity<UsuarioResposta> cadastrar(@Valid @RequestBody CadastroRequisicao dados) {
        Cliente cliente = new Cliente(dados.nome(), dados.cpf(), dados.email(), dados.telefone(),
                dados.rua(), dados.bairro(), dados.numeroCasa(), dados.cidade(),
                dados.estado(), dados.paisNacao());
        Cliente salvo = contas.cadastrar(cliente, dados.senha());
        return ResponseEntity.created(URI.create("/clientes/" + salvo.getId()))
                .body(UsuarioResposta.de(salvo, null));
    }

    @PostMapping("/login")
    public UsuarioResposta entrar(@Valid @RequestBody LoginRequisicao dados) {
        Cliente cliente = contas.autenticar(dados.email(), dados.senha());
        return UsuarioResposta.de(cliente, sessoes.abrir(cliente));
    }

    @Autenticado
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(@RequestAttribute(AdminInterceptor.TOKEN) String token) {
        sessoes.encerrar(token);
    }

    @SomenteAdmin
    @GetMapping("/clientes")
    public List<ClienteResposta> listar() {
        return clientes.listarTodos().stream().map(ClienteResposta::de).toList();
    }

    @Autenticado
    @GetMapping("/clientes/{id}")
    public ClienteResposta buscar(@PathVariable Long id,
                                  @RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario) {
        exigirAcesso(usuario, id);
        return ClienteResposta.de(clientes.buscarPorId(id).orElseThrow(ContaController::naoEncontrado));
    }

    @Autenticado
    @PutMapping("/clientes/{id}")
    public ClienteResposta atualizar(@PathVariable Long id, @Valid @RequestBody AtualizacaoRequisicao dados,
                                     @RequestAttribute(AdminInterceptor.USUARIO) Cliente usuario) {
        exigirAcesso(usuario, id);
        return ClienteResposta.de(contas.atualizar(id, cliente -> {
            cliente.setNome(dados.nome());
            cliente.setEmail(dados.email());
            cliente.setTelefone(dados.telefone());
            cliente.setRua(dados.rua());
            cliente.setBairro(dados.bairro());
            cliente.setNumeroCasa(dados.numeroCasa());
            cliente.setCidade(dados.cidade());
            cliente.setEstado(dados.estado());
            cliente.setPaisNacao(dados.paisNacao());
        }));
    }

    @SomenteAdmin
    @DeleteMapping("/clientes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        clientes.buscarPorId(id).orElseThrow(ContaController::naoEncontrado);
        clientes.removerConta(id);
    }

    static void exigirAcesso(Cliente usuario, Long id) {
        if (!usuario.getId().equals(id) && !"ADMIN".equalsIgnoreCase(usuario.getPerfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito à própria conta.");
        }
    }

    static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente não encontrado.");
    }
}
