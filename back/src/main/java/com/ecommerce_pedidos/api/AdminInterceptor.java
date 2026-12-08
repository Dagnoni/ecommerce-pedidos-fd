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

    static final String USUARIO = "usuarioAutenticado";
    static final String TOKEN = "tokenAutenticado";

    private final SessaoService sessoes;

    public AdminInterceptor(SessaoService sessoes) {
        this.sessoes = sessoes;
    }

    @Override
    public boolean preHandle(HttpServletRequest requisicao, HttpServletResponse resposta, Object destino) {
        // a verificação prévia do CORS (OPTIONS) não é um HandlerMethod e passa direto
        if (!(destino instanceof HandlerMethod metodo)) {
            return true;
        }
        boolean admin = metodo.hasMethodAnnotation(SomenteAdmin.class)
                || metodo.getBeanType().isAnnotationPresent(SomenteAdmin.class);
        if (!admin && !metodo.hasMethodAnnotation(Autenticado.class)
                && !metodo.getBeanType().isAnnotationPresent(Autenticado.class)) {
            return true;
        }
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        String token = cabecalho != null && cabecalho.regionMatches(true, 0, "Bearer ", 0, 7)
                ? cabecalho.substring(7) : "";
        Cliente usuario = sessoes.usuarioDo(token)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Sessão expirada. Entre novamente."));
        if (admin && !"ADMIN".equalsIgnoreCase(usuario.getPerfil())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso permitido somente ao administrador.");
        }
        requisicao.setAttribute(USUARIO, usuario);
        requisicao.setAttribute(TOKEN, token);
        return true;
    }
}
