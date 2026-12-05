package com.example.futvolei.servico.impl;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Turma;
import com.example.futvolei.repository.AlunoRepository;
import com.example.futvolei.repository.TurmaRepository;
import com.example.futvolei.servico.TurmaServico;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TurmaServicoImpl implements TurmaServico {

    private final TurmaRepository turmaRepository;
    private final AlunoRepository alunoRepository;

    public TurmaServicoImpl(TurmaRepository turmaRepository, AlunoRepository alunoRepository) {
        this.turmaRepository = turmaRepository;
        this.alunoRepository = alunoRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Turma> listarTurmas() {
        return turmaRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Turma buscarPorId(Long id) {
        return turmaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Turma não encontrada com id: " + id));
    }

    @Override
    @Transactional
    public Turma salvar(Turma turma) {
        if (turma == null) {
            throw new IllegalArgumentException("Turma não pode ser nula");
        }

        if (turma.getProfessor() == null) {
            throw new IllegalArgumentException("Professor da turma é obrigatório");
        }

        if (turma.getCapacidade() == null || turma.getCapacidade() <= 0) {
            throw new IllegalArgumentException("Capacidade da turma deve ser maior que zero");
        }

        return turmaRepository.save(turma);
    }

    @Override
    @Transactional
    public Turma atualizar(Long id, Turma turma) {
        Turma atual = buscarPorId(id);

        if (turma.getNome() != null) {
            atual.setNome(turma.getNome());
        }
        if (turma.getNivel() != null) {
            atual.setNivel(turma.getNivel());
        }
        if (turma.getHorario() != null) {
            atual.setHorario(turma.getHorario());
        }
        if (turma.getDiaSemana() != null) {
            atual.setDiaSemana(turma.getDiaSemana());
        }
        if (turma.getCapacidade() != null) {
            atual.setCapacidade(turma.getCapacidade());
        }
        if (turma.getLocal() != null) {
            atual.setLocal(turma.getLocal());
        }
        if (turma.getStatus() != null) {
            atual.setStatus(turma.getStatus());
        }
        if (turma.getProfessor() != null) {
            atual.setProfessor(turma.getProfessor());
        }

        return turmaRepository.save(atual);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!turmaRepository.existsById(id)) {
            throw new EntityNotFoundException("Turma não encontrada com id: " + id);
        }
        turmaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void matricularAluno(Long turmaId, Long alunoId) {
        Turma turma = buscarPorId(turmaId);
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com id: " + alunoId));

        if (turma.getAlunos().size() >= turma.getCapacidade()) {
            throw new IllegalStateException("A turma está cheia");
        }

        if (turma.getAlunos().contains(aluno)) {
            throw new IllegalStateException("Aluno já matriculado nesta turma");
        }

        turma.getAlunos().add(aluno);
        aluno.getTurmas().add(turma);

        turmaRepository.save(turma);
        alunoRepository.save(aluno);
    }

    @Override
    @Transactional
    public void removerAluno(Long turmaId, Long alunoId) {
        Turma turma = buscarPorId(turmaId);
        Aluno aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com id: " + alunoId));

        if (!turma.getAlunos().contains(aluno)) {
            throw new IllegalStateException("Aluno não está matriculado nesta turma");
        }

        turma.getAlunos().remove(aluno);
        aluno.getTurmas().remove(turma);

        turmaRepository.save(turma);
        alunoRepository.save(aluno);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Turma> buscarPorNivel(Turma.Nivel nivel) {
        return turmaRepository.findByNivel(nivel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Turma> buscarTurmasComVagas() {
        return turmaRepository.buscarTurmasComVagas();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Turma> listarTodas() {
        return turmaRepository.findAll();
    }
}