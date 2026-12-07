package com.ecommerce_pedidos.api;

import com.ecommerce_pedidos.modelo.Cliente;
import com.ecommerce_pedidos.service.SessaoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AdminInterceptor implements HandlerInterceptor {

    private final SessaoService sessoes;

    public AdminInterceptor(SessaoService sessoes) {
        this.sessoes = sessoes;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object destino) {
        // a verificação prévia do CORS (OPTIONS) não é um HandlerMethod e passa direto
        if (!(destino instanceof HandlerMethod metodo)
                || (!metodo.hasMethodAnnotation(SomenteAdmin.class)
                    && !metodo.getBeanType().isAnnotationPresent(SomenteAdmin.class))) {
            return true;
        }
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        Cliente usuario = (cabecalho != null && cabecalho.startsWith("Bearer ")
                ? sessoes.usuarioDo(cabecalho.substring(7))
                : java.util.Optional.<Cliente>empty())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Sessão expirada. Entre novamente."));
        if (!"ADMIN".equalsIgnoreCase(usuario.getPerfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido somente ao administrador.");
        }
        return true;
    }
}
