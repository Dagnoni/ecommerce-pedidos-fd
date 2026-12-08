package com.ecommerce_pedidos.api;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.modelo.Produto;
import com.ecommerce_pedidos.persistencia.RepositorioCliente;
import com.ecommerce_pedidos.persistencia.RepositorioPedido;
import com.ecommerce_pedidos.persistencia.RepositorioProduto;
import com.ecommerce_pedidos.service.SessaoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiRestIT {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired RepositorioCliente clientes;
    @Autowired RepositorioProduto produtos;
    @Autowired RepositorioPedido pedidos;
    @Autowired SessaoService sessoes;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entidades;

    private Cliente titular;
    private Cliente outro;
    private Produto produto;
    private String authTitular;
    private String authOutro;

    @BeforeEach
    void preparar() {
        titular = clientes.saveAndFlush(cliente("93541134780", "titular@exemplo.test"));
        outro = clientes.saveAndFlush(cliente("39053344705", "outro@exemplo.test"));
        produto = produtos.saveAndFlush(new Produto("TESTE-REST", "Monitor", new BigDecimal("100.00"), 5));
        authTitular = "Bearer " + sessoes.abrir(titular);
        authOutro = "Bearer " + sessoes.abrir(outro);
    }

    @Test
    void cadastroNormalizaEmailProtegePerfilEGuardaHash() throws Exception {
        String location = mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro("52998224725", "API@EXEMPLO.TEST", "senha-academica")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("api@exemplo.test"))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.senhaHash").doesNotExist())
                .andReturn().getResponse().getHeader("Location");
        var salvo = clientes.findFirstByEmailOrderById("api@exemplo.test").orElseThrow();
        assertEquals("/clientes/" + salvo.getId(), location);
        assertTrue(new BCryptPasswordEncoder().matches("senha-academica", salvo.getSenhaHash()));
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":" API@EXEMPLO.TEST ","senha":"senha-incorreta"}
                                """))
                .andExpect(status().isUnauthorized());
        String login = mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":" API@EXEMPLO.TEST ","senha":"senha-academica"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andReturn().getResponse().getContentAsString();
        mvc.perform(get(location).header("Authorization", "Bearer " + json.readTree(login).get("token").asText()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.senhaHash").doesNotExist());
    }

    @Test
    void cadastroRejeitaCpfInvalidoEmailInvalidoESenhaAcimaDe72Bytes() throws Exception {
        for (String dados : new String[] {
                cadastro("11111111111", "api@exemplo.test", "segredo"),
                cadastro("52998224725", "email-invalido", "segredo"),
                cadastro("52998224725", "api@exemplo.test", "ç".repeat(37))
        }) {
            mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON).content(dados))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void cadastroRejeitaCpfDuplicado() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro(titular.getCpf(), "api@exemplo.test", "segredo")))
                .andExpect(status().isConflict());
    }

    @Test
    void cadastroRejeitaEmailDuplicadoIgnorandoCaixa() throws Exception {
        mvc.perform(post("/clientes").contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro("52998224725", "TITULAR@EXEMPLO.TEST", "segredo")))
                .andExpect(status().isConflict());
    }

    @Test
    void checkoutExigeSessaoEDonoCorreto() throws Exception {
        mvc.perform(post("/pedidos")).andExpect(status().isUnauthorized());
        mvc.perform(post("/pedidos").header("Authorization", "Bearer invalido"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(outro.getId(), produto.getId(), 1, "PIX")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/clientes/{id}/pedidos", outro.getId()).header("Authorization", authTitular))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/produtos").header("Authorization", authTitular))
                .andExpect(status().isForbidden());
        mvc.perform(get("/clientes").header("Authorization", authTitular)).andExpect(status().isForbidden());
        mvc.perform(get("/clientes/{id}", outro.getId()).header("Authorization", authTitular))
                .andExpect(status().isForbidden());
    }

    @Test
    void checkoutUsaEstoquePrecoFreteEClienteDoServidor() throws Exception {
        String location = mvc.perform(post("/pedidos").header("Authorization", authTitular)
                        .contentType(MediaType.APPLICATION_JSON).content(compra(null, produto.getId(), 2, "PIX")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("PAGO"))
                .andExpect(jsonPath("$.frete").value(15))
                .andExpect(jsonPath("$.total").value(215))
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(100))
                .andReturn().getResponse().getHeader("Location");
        assertEquals(3, produto.getQuantidadeEmEstoque());
        produto.setPreco(new BigDecimal("110.00"));
        entidades.flush();
        entidades.clear();
        mvc.perform(get(location).header("Authorization", authTitular)).andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].precoUnitario").value(100));
        mvc.perform(get(location).header("Authorization", authOutro)).andExpect(status().isForbidden());
        mvc.perform(get("/pedidos").header("Authorization", authOutro)).andExpect(content().json("[]"));
        mvc.perform(get("/clientes/{id}/pedidos", titular.getId()).header("Authorization", authTitular))
                .andExpect(jsonPath("$[0].situacao").value("PAGO"));
        mvc.perform(get("/movimentos").header("Authorization", tornarAdmin()))
                .andExpect(jsonPath("$[0].tipo").value("venda"));
    }

    @Test
    void boletoFicaAbertoESemBaixaDeEstoque() throws Exception {
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, produto.getId(), 3, "BOLETO")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.situacao").value("ABERTO"))
                .andExpect(jsonPath("$.frete").value(0));
        assertEquals(5, produto.getQuantidadeEmEstoque());
        mvc.perform(get("/movimentos").header("Authorization", tornarAdmin())).andExpect(content().json("[]"));
    }

    @Test
    void checkoutSemEstoqueNaoGravaPedido() throws Exception {
        long antes = pedidos.count();
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, produto.getId(), 6, "CARTAO_CREDITO")))
                .andExpect(status().isConflict());
        assertEquals(antes, pedidos.count());
        assertEquals(5, produto.getQuantidadeEmEstoque());
    }

    @Test
    void checkoutRejeitaProdutoInexistente() throws Exception {
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, Long.MAX_VALUE, 1, "PIX")))
                .andExpect(status().isNotFound());
    }

    @Test
    void checkoutRejeitaProdutoInativo() throws Exception {
        produto.desativar();
        entidades.flush();
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, produto.getId(), 1, "PIX")))
                .andExpect(status().isConflict());
    }

    @Test
    void checkoutRejeitaQuantidadeInvalida() throws Exception {
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, produto.getId(), 0, "PIX")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void logoutRevogaToken() throws Exception {
        mvc.perform(get("/pedidos").header("Authorization", authTitular)).andExpect(status().isOk());
        mvc.perform(post("/logout").header("Authorization", authTitular)).andExpect(status().isNoContent());
        mvc.perform(get("/pedidos").header("Authorization", authTitular)).andExpect(status().isUnauthorized());
        mvc.perform(post("/logout").header("Authorization", authTitular)).andExpect(status().isUnauthorized());
    }

    @Test
    void adminEditaProdutoEPreservaEstoque() throws Exception {
        String auth = tornarAdmin();
        String dados = """
                {"codigo":"TESTE-NOVO","nome":"Teclado","preco":50,"estoque":3}
                """;
        String location = mvc.perform(post("/produtos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location)).andExpect(status().isOk()).andExpect(jsonPath("$.estoque").value(3));
        mvc.perform(put(location).header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                        .content(dados.replace("Teclado", "Teclado USB").replace("3", "10")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Teclado USB"))
                .andExpect(jsonPath("$.estoque").value(3));
        mvc.perform(delete(location).header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isNotFound());
        mvc.perform(post(location + "/reativar").header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(get(location)).andExpect(status().isOk());
    }

    @Test
    void movimentoTemLocalizacaoEAtualizaEstoque() throws Exception {
        String auth = tornarAdmin();
        String dados = """
                {"tipo":"entrada","produtoId":%d,"quantidade":2,"data":"%s","motivo":"Reposição"}
                """.formatted(produto.getId(), LocalDate.now());
        String location = mvc.perform(post("/movimentos").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content(dados))
                .andExpect(status().isCreated()).andReturn().getResponse().getHeader("Location");
        mvc.perform(get(location).header("Authorization", auth)).andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(2));
        mvc.perform(get("/produtos/{id}", produto.getId())).andExpect(jsonPath("$.estoque").value(7));
    }

    @Test
    void atualizacaoDeContaMantemIdentidadeEPerfil() throws Exception {
        mvc.perform(put("/clientes/{id}", titular.getId()).header("Authorization", authTitular)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Nome atualizado","email":"ATUALIZADO@EXEMPLO.TEST","perfil":"ADMIN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value(titular.getCpf()))
                .andExpect(jsonPath("$.perfil").value("CLIENTE"))
                .andExpect(jsonPath("$.email").value("atualizado@exemplo.test"));
    }

    @Test
    void exclusaoDeClienteComPedidoRetornaConflito() throws Exception {
        String auth = tornarAdmin();
        mvc.perform(post("/pedidos").header("Authorization", authTitular).contentType(MediaType.APPLICATION_JSON)
                        .content(compra(null, produto.getId(), 1, "PIX")))
                .andExpect(status().isCreated());
        mvc.perform(delete("/clientes/{id}", titular.getId()).header("Authorization", auth))
                .andExpect(status().isConflict());
    }

    private String tornarAdmin() {
        entidades.flush();
        jdbc.update("UPDATE cliente SET perfil = 'ADMIN' WHERE id = ?", outro.getId());
        entidades.clear();
        return authOutro;
    }

    private static Cliente cliente(String cpf, String email) {
        return new Cliente("Cliente", cpf, email, null, null, null, null, null, null, null);
    }

    private static String cadastro(String cpf, String email, String senha) {
        return """
                {"nome":"Cliente REST","cpf":"%s","email":"%s","senha":"%s","perfil":"ADMIN"}
                """.formatted(cpf, email, senha);
    }

    private static String compra(Long cliente, Long produto, int quantidade, String forma) {
        return """
                {"clienteId":%s,"itens":[{"produtoId":%d,"quantidade":%d}],"formaPagamento":"%s"}
                """.formatted(cliente, produto, quantidade, forma);
    }
}
