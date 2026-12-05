package com.example.futvolei.servico;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Turma;

import java.util.List;

public interface TurmaServico {

    List<Turma> listarTurmas();

    Turma buscarPorId(Long id);

    Turma salvar(Turma turma);

    Turma atualizar(Long id, Turma turma);

    void deletar(Long id);

    void matricularAluno(Long turmaId, Long alunoId);

    void removerAluno(Long turmaId, Long alunoId);

    List<Turma> buscarPorNivel(Turma.Nivel nivel);

    List<Turma> buscarTurmasComVagas();

    List<Turma> listarTodas();
}