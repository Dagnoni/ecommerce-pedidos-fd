package com.ecommerce_pedidos.api;

import java.sql.SQLException;
import java.util.Map;

import com.ecommerce_pedidos.excecao.CredenciaisInvalidasException;
import com.ecommerce_pedidos.excecao.EstoqueInsuficienteException;
import com.ecommerce_pedidos.excecao.RepositorioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

/** Devolve os erros como {"mensagem": "..."}, formato lido pelo front. */
@RestControllerAdvice
public class TratamentoDeErros {

    private static final Logger LOG = LoggerFactory.getLogger(TratamentoDeErros.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> validacao(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .findFirst().orElse("Dados inválidos.");
        return resposta(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String, String>> formato(Exception e) {
        return resposta(HttpStatus.BAD_REQUEST, "Requisição em formato inválido.");
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, String>> credenciais(CredenciaisInvalidasException e) {
        return resposta(HttpStatus.UNAUTHORIZED, e.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> argumento(IllegalArgumentException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler({IllegalStateException.class, EstoqueInsuficienteException.class})
    public ResponseEntity<Map<String, String>> conflito(Exception e) {
        return resposta(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> status(ResponseStatusException e) {
        return ResponseEntity.status(e.getStatusCode()).body(Map.of("mensagem", String.valueOf(e.getReason())));
    }

    @ExceptionHandler({RepositorioException.class, DataIntegrityViolationException.class})
    public ResponseEntity<Map<String, String>> persistencia(RuntimeException e) {
        for (Throwable causa = e; causa != null; causa = causa.getCause()) {
            if (causa instanceof SQLException sql) {
                if (sql.getErrorCode() == 1062) {
                    return resposta(HttpStatus.CONFLICT, "Já existe um registro com esses dados.");
                }
                if (sql.getErrorCode() == 1451) {
                    return resposta(HttpStatus.CONFLICT, "O registro está vinculado a outros dados.");
                }
            }
        }
        LOG.error("Erro de persistência", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Não foi possível concluir a operação. Tente novamente.");
    }

    private ResponseEntity<Map<String, String>> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("mensagem", mensagem));
    }
}
