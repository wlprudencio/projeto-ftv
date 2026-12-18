package com.example.futvolei.controller;

import com.example.futvolei.model.Turma;
import com.example.futvolei.servico.TurmaServico;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST de turmas (JSON). Os erros viram respostas com status e mensagem em {@link ApiExceptionHandler}.
 */
@RestController
@RequestMapping("/api/turmas")
public class TurmaController {

    private static final Logger logger = LoggerFactory.getLogger(TurmaController.class);

    private final TurmaServico turmaServico;

    public TurmaController(TurmaServico turmaServico) {
        this.turmaServico = turmaServico;
    }

    @GetMapping
    public List<Turma> listar() {
        return turmaServico.listarTodas();
    }

    @GetMapping("/{id}")
    public Turma buscarPorId(@PathVariable Long id) {
        return turmaServico.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<Turma> criar(@Valid @RequestBody Turma turma) {
        Turma nova = turmaServico.salvar(turma);
        logger.info("Turma criada pela API: {}", nova.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(nova);
    }

    @PutMapping("/{id}")
    public Turma atualizar(@PathVariable Long id, @Valid @RequestBody Turma turma) {
        Turma atual = turmaServico.buscarPorId(id);
        if (turma.getCapacidade() != null && turma.getCapacidade() < atual.getAlunosMatriculados()) {
            throw new IllegalArgumentException("A capacidade não pode ser menor que o número de alunos matriculados ("
                    + atual.getAlunosMatriculados() + ")");
        }
        return turmaServico.atualizar(id, turma);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        turmaServico.deletar(id);
        logger.info("Turma excluída pela API: {}", id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{turmaId}/matricular/{alunoId}")
    public ResponseEntity<Void> matricularAluno(@PathVariable Long turmaId, @PathVariable Long alunoId) {
        turmaServico.matricularAluno(turmaId, alunoId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{turmaId}/remover/{alunoId}")
    public ResponseEntity<Void> removerAluno(@PathVariable Long turmaId, @PathVariable Long alunoId) {
        turmaServico.removerAluno(turmaId, alunoId);
        return ResponseEntity.noContent().build();
    }
}
