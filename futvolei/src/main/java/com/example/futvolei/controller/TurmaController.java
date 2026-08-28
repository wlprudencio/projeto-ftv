package com.example.futvolei.controller;

import com.example.futvolei.model.Turma;
import com.example.futvolei.servico.TurmaServico;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController  // ✅ Retorna JSON
@RequestMapping("/api/turmas")
public class TurmaController {

    private static Class<TurmaController> java;
    private static final Logger logger = LoggerFactory.getLogger(TurmaController.java);

    @Autowired
    private TurmaServico turmaServico;

    /**
     * Lista todas as turmas
     */
    @GetMapping
    public ResponseEntity<List<Turma>> listar() {
        try {
            List<Turma> turmas = turmaServico.listarTodas();
            return ResponseEntity.ok(turmas);
        } catch (Exception e) {
            logger.error("Erro ao listar turmas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Busca turma por ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<Turma> buscarPorId(@PathVariable Long id) {
        try {
            Turma turma = turmaServico.buscarPorId(id);
            return ResponseEntity.ok(turma);
        } catch (Exception e) {
            logger.error("Turma não encontrada: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Cria nova turma
     */
    @PostMapping
    public ResponseEntity<Turma> criar(@Valid @RequestBody Turma turma) {  // ✅ @Valid
        try {
            Turma novaTurma = turmaServico.salvar(turma);
            logger.info("Turma criada com sucesso: {}", novaTurma.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(novaTurma);
        } catch (Exception e) {
            logger.error("Erro ao criar turma", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Atualiza turma existente
     */
    @PutMapping("/{id}")  // ✅ Novo!
    public ResponseEntity<Turma> atualizar(@PathVariable Long id,
                                           @Valid @RequestBody Turma turma) {
        try {
            Turma turmaAtualizada = turmaServico.atualizar(id, turma);
            logger.info("Turma atualizada: {}", id);
            return ResponseEntity.ok(turmaAtualizada);
        } catch (Exception e) {
            logger.error("Erro ao atualizar turma: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Deleta turma
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        try {
            turmaServico.deletar(id);
            logger.info("Turma deletada: {}", id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Erro ao deletar turma: {}", id, e);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Matricula aluno em turma
     */
    @PostMapping("/{turmaId}/matricular/{alunoId}")
    public ResponseEntity<Void> matricularAluno(@PathVariable Long turmaId,
                                                @PathVariable Long alunoId) {
        try {
            turmaServico.matricularAluno(turmaId, alunoId);
            logger.info("Aluno {} matriculado na turma {}", alunoId, turmaId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Erro ao matricular aluno", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Remove aluno de turma
     */
    @DeleteMapping("/{turmaId}/remover/{alunoId}")  // ✅ Novo!
    public ResponseEntity<Void> removerAluno(@PathVariable Long turmaId,
                                             @PathVariable Long alunoId) {
        try {
            turmaServico.removerAluno(turmaId, alunoId);
            logger.info("Aluno {} removido da turma {}", alunoId, turmaId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("Erro ao remover aluno", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}