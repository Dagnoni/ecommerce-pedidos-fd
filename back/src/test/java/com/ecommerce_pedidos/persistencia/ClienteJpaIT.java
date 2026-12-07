package com.ecommerce_pedidos.persistencia;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.ecommerce_pedidos.service.ClienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.excecao.RepositorioException;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ClienteJpaIT {

    @Autowired
    private ClienteService service;
    private Cliente cliente;
    private Long idCriado;

    @BeforeEach
    void prepararCenario() {

        idCriado = null;

        String cpf = String.format("%011d",
                java.util.concurrent.ThreadLocalRandom.current()
                        .nextLong(100_000_000_000L));

        String email = UUID.randomUUID() + "@exemplo.com";

        cliente = new Cliente(
                "Cliente de Teste",
                cpf,
                email,
                "11999990000",
                "Rua de Teste",
                "Centro",
                100,
                "São Carlos",
                "SP",
                "Brasil"
        );
    }

    @AfterEach
    void limparCenario() {

        if (idCriado != null
                && service.buscarPorId(idCriado).isPresent()) {

            service.remover(idCriado);
        }
    }

    private void cadastrarCliente() {

        service.salvar(cliente);
        idCriado = cliente.getId();
    }

    // ---------- CREATE ----------

    @Test
    @DisplayName("Deve cadastrar cliente e gerar ID")
    void deveCadastrarCliente() {

        assertNull(cliente.getId());

        cadastrarCliente();

        assertNotNull(cliente.getId());

        Cliente encontrado = service.buscarPorId(idCriado)
                .orElseThrow();

        assertEquals(cliente.getNome(), encontrado.getNome());
        assertEquals(cliente.getCpf(), encontrado.getCpf());
        assertEquals(cliente.getEmail(), encontrado.getEmail());
    }

    // ---------- READ ----------

    @Test
    @DisplayName("Deve buscar cliente pelo ID")
    void deveBuscarClientePorId() {

        cadastrarCliente();

        Cliente encontrado = service.buscarPorId(idCriado)
                .orElseThrow();

        assertEquals(idCriado, encontrado.getId());
        assertEquals(cliente.getCpf(), encontrado.getCpf());
    }

    @Test
    @DisplayName("Deve buscar cliente pelo e-mail")
    void deveBuscarClientePorEmail() {

        cadastrarCliente();

        Cliente encontrado = service.buscarPorEmail(cliente.getEmail())
                .orElseThrow();

        assertEquals(idCriado, encontrado.getId());
    }

    @Test
    @DisplayName("Deve listar os clientes cadastrados")
    void deveListarClientes() {

        cadastrarCliente();

        boolean encontrado = service.listarTodos()
                .stream()
                .anyMatch(c -> idCriado.equals(c.getId()));

        assertTrue(encontrado);
    }

    // ---------- UPDATE ----------

    @Test
    @DisplayName("Deve atualizar cliente existente")
    void deveAtualizarCliente() {

        cadastrarCliente();

        cliente.setNome("Cliente Atualizado");
        cliente.setCidade("Araraquara");

        service.salvar(cliente);

        Cliente atualizado = service.buscarPorId(idCriado)
                .orElseThrow();

        assertAll(
                () -> assertEquals(idCriado, atualizado.getId()),
                () -> assertEquals(
                        "Cliente Atualizado", atualizado.getNome()),
                () -> assertEquals(
                        "Araraquara", atualizado.getCidade())
        );
    }

    // ---------- DELETE ----------

    @Test
    @DisplayName("Deve excluir cliente cadastrado")
    void deveExcluirCliente() {

        cadastrarCliente();

        service.remover(idCriado);

        assertTrue(service.buscarPorId(idCriado).isEmpty());
    }

    // ---------- EXCEÇÕES ----------

    @Test
    @DisplayName("Deve recusar cadastro com CPF duplicado")
    void deveRecusarCpfDuplicado() {

        cadastrarCliente();

        Cliente duplicado = new Cliente(
                "Outro Cliente",
                cliente.getCpf(),
                "outro@exemplo.com",
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );

        assertThrows(
                RepositorioException.class,
                () -> service.salvar(duplicado)
        );
    }

    @Test
    @DisplayName("Deve recusar exclusão com ID nulo")
    void deveRecusarExclusaoComIdNulo() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.remover(null)
        );
    }

    @Test
    @DisplayName("Deve recusar exclusão de cliente inexistente")
    void deveRecusarExclusaoDeClienteInexistente() {

        cadastrarCliente();

        service.remover(idCriado);

        assertThrows(
                RepositorioException.class,
                () -> service.remover(idCriado)
        );
    }
}