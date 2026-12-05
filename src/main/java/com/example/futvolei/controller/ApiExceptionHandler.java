package com.example.futvolei.controller;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Transforma as exceções da API REST em respostas JSON com o status HTTP certo:
 * <pre>{ "status": 400, "erro": "mensagem", "campos": { ... } }</pre>
 * Assim os controllers da API não precisam de try/catch.
 */
@RestControllerAdvice(assignableTypes = {TurmaController.class, AgendamentoController.class})
public class ApiExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ApiExceptionHandler.class);

    private static ResponseEntity<Map<String, Object>> resposta(HttpStatus status, String erro) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("status", status.value());
        corpo.put("erro", erro);
        return ResponseEntity.status(status).body(corpo);
    }

    /** Recurso não existe (ex.: turma ou agendamento com id inexistente). */
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> naoEncontrado(EntityNotFoundException e) {
        return resposta(HttpStatus.NOT_FOUND, e.getMessage());
    }

    /** Dado recusado por regra de negócio (ex.: aula no passado, conflito de horário). */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> dadoInvalido(IllegalArgumentException e) {
        return resposta(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    /** Ação que o estado atual não permite (ex.: turma cheia, cancelar aula que já passou). */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> conflito(IllegalStateException e) {
        return resposta(HttpStatus.CONFLICT, e.getMessage());
    }

    /** Excluir algo que ainda tem registros ligados (ex.: turma com agendamentos). */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> vinculado(DataIntegrityViolationException e) {
        return resposta(HttpStatus.CONFLICT, "O registro tem outros dados ligados a ele e não pode ser alterado ou excluído");
    }

    /** Falha no @Valid do corpo: devolve o erro de cada campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validacao(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        for (FieldError f : e.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(f.getField(), f.getDefaultMessage());
        }
        ResponseEntity<Map<String, Object>> r = resposta(HttpStatus.BAD_REQUEST, "Dados inválidos");
        r.getBody().put("campos", campos);
        return r;
    }

    /** JSON malformado ou valor num formato errado (ex.: data "31/12/2026" em vez de "2026-12-31"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalido(HttpMessageNotReadableException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido. Confira o JSON e os formatos (data yyyy-MM-dd, hora HH:mm).");
    }

    /** Parâmetro da URL no tipo errado (ex.: /nivel/FACIL ou /data/ontem). */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametroInvalido(MethodArgumentTypeMismatchException e) {
        return resposta(HttpStatus.BAD_REQUEST, "Valor inválido para '" + e.getName() + "': " + e.getValue());
    }

    /** Qualquer outro erro: 500, com o detalhe só no log. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> inesperado(Exception e) {
        logger.error("Erro inesperado na API", e);
        return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Tente novamente.");
    }
}
