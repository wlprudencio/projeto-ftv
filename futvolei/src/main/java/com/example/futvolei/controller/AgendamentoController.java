package com.example.futvolei.controller;

import com.example.futvolei.model.Agendamento;
import com.example.futvolei.servico.AgendamentoServico;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private static final Logger logger = LoggerFactory.getLogger(AgendamentoController.class);

    @Autowired
    private AgendamentoServico agendamentoServico;

    /**
     * Lista todos os agendamentos
     */
    @GetMapping
    public ResponseEntity<List<Agendamento>> listar() {
        try {
            List<Agendamento> agendamentos = agendamentoServico.listarTodos();
            return ResponseEntity.ok(agendamentos);
        } catch (Exception e) {
            logger.error("Erro ao listar agendamentos", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Busca agendamento por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Agendamento> buscarPorId(@PathVariable Long id) {
        try {
            Agendamento agendamento = agendamentoServico.buscarPorId(id);
            return ResponseEntity.ok(agendamento);
        } catch (Exception e) {
            logger.error("Agendamento não encontrado: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cria novo agendamento
     */
    @PostMapping
    public ResponseEntity<Agendamento> criar(@Valid @RequestBody Agendamento agendamento) {  // ✅ @Valid
        try {
            // ✅ Validação de negócio (ex: data não pode ser no passado)
            if (agendamento.getData() != null && agendamento.getData().isBefore(java.time.LocalDate.now())) {
                Map<String, String> erro = new HashMap<>();
                erro.put("erro", "Data não pode ser no passado");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            Agendamento novoAgendamento = agendamentoServico.salvar(agendamento);
            logger.info("Agendamento criado com sucesso: {}", novoAgendamento.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(novoAgendamento);
        } catch (IllegalArgumentException e) {
            logger.warn("Erro de validação ao criar agendamento: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.error("Erro ao criar agendamento", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Atualiza agendamento existente
     */
    @PutMapping("/{id}")  // ✅ Novo!
    public ResponseEntity<Agendamento> atualizar(@PathVariable Long id,
                                                 @Valid @RequestBody Agendamento agendamento) {
        try {
            // ✅ Validação de negócio
            if (agendamento.getData() != null && agendamento.getData().isBefore(java.time.LocalDate.now())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
            }

            Agendamento atualizado = agendamentoServico.atualizar(id, agendamento);
            logger.info("Agendamento atualizado: {}", id);
            return ResponseEntity.ok(atualizado);
        } catch (Exception e) {
            logger.error("Erro ao atualizar agendamento: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cancela/deleta agendamento
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        try {
            agendamentoServico.deletar(id);
            logger.info("Agendamento cancelado: {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Erro ao cancelar agendamento: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Busca agendamentos por data (filtro)
     */
    @GetMapping("/data/{data}")  // ✅ Novo!
    public ResponseEntity<List<Agendamento>> buscarPorData(@PathVariable String data) {
        try {
            // Converter string para LocalDate (formato: yyyy-MM-dd)
            java.time.LocalDate dataBuscada = java.time.LocalDate.parse(data);
            List<Agendamento> agendamentos = agendamentoServico.buscarPorData(dataBuscada);
            return ResponseEntity.ok(agendamentos);
        } catch (java.time.format.DateTimeParseException e) {
            logger.warn("Formato de data inválido: {}", data);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            logger.error("Erro ao buscar agendamentos por data", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Busca agendamentos por nível (iniciante, intermediário, avançado)
     */
    @GetMapping("/nivel/{nivel}")  // ✅ Novo!
    public ResponseEntity<List<Agendamento>> buscarPorNivel(@PathVariable String nivel) {
        try {
            List<Agendamento> agendamentos = agendamentoServico.buscarPorNivel(Agendamento.Nivel.valueOf(nivel));
            return ResponseEntity.ok(agendamentos);
        } catch (Exception e) {
            logger.error("Erro ao buscar agendamentos por nível", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}