package com.example.futvolei.controller;

import com.example.futvolei.model.Agendamento;
import com.example.futvolei.servico.AgendamentoServico;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * API REST de agendamentos (JSON). As regras (data no passado, conflito de horário...) ficam no serviço;
 * os erros viram respostas com status e mensagem em {@link ApiExceptionHandler}.
 */
@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private static final Logger logger = LoggerFactory.getLogger(AgendamentoController.class);

    private final AgendamentoServico agendamentoServico;

    public AgendamentoController(AgendamentoServico agendamentoServico) {
        this.agendamentoServico = agendamentoServico;
    }

    @GetMapping
    public List<Agendamento> listar() {
        return agendamentoServico.listarTodos();
    }

    @GetMapping("/{id}")
    public Agendamento buscarPorId(@PathVariable Long id) {
        return agendamentoServico.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Agendamento> criar(@Valid @RequestBody Agendamento agendamento) {
        Agendamento novo = agendamentoServico.salvar(agendamento);
        logger.info("Agendamento criado pela API: {}", novo.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(novo);
    }

    @PutMapping("/{id}")
    public Agendamento atualizar(@PathVariable Long id, @Valid @RequestBody Agendamento agendamento) {
        return agendamentoServico.atualizar(id, agendamento);
    }

    /** Marca a aula como CONFIRMADO. */
    @PostMapping("/{id}/confirmar")
    public Agendamento confirmar(@PathVariable Long id) {
        return agendamentoServico.confirmar(id);
    }

    /** Marca a aula como CANCELADO (o registro continua existindo). */
    @PostMapping("/{id}/cancelar")
    public Agendamento cancelar(@PathVariable Long id) {
        return agendamentoServico.cancelar(id);
    }

    /** Exclui o agendamento de vez. Para só cancelar, use POST /{id}/cancelar. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        agendamentoServico.deletar(id);
        logger.info("Agendamento excluído pela API: {}", id);
        return ResponseEntity.noContent().build();
    }

    /** Agendamentos de uma data (formato yyyy-MM-dd). */
    @GetMapping("/data/{data}")
    public List<Agendamento> buscarPorData(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return agendamentoServico.buscarPorData(data);
    }

    /** Agendamentos por nível: INICIANTE, INTERMEDIARIO ou AVANCADO. */
    @GetMapping("/nivel/{nivel}")
    public List<Agendamento> buscarPorNivel(@PathVariable Agendamento.Nivel nivel) {
        return agendamentoServico.buscarPorNivel(nivel);
    }
}
