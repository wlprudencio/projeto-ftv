package com.example.futvolei.servico.impl;

import com.example.futvolei.model.Agendamento;
import com.example.futvolei.model.Turma;
import com.example.futvolei.repository.AgendamentoRepository;
import com.example.futvolei.repository.TurmaRepository;
import com.example.futvolei.servico.AgendamentoServico;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AgendamentoServicoImpl implements AgendamentoServico {

    private final AgendamentoRepository agendamentoRepository;
    private final TurmaRepository turmaRepository;

    public AgendamentoServicoImpl(AgendamentoRepository agendamentoRepository, TurmaRepository turmaRepository) {
        this.agendamentoRepository = agendamentoRepository;
        this.turmaRepository = turmaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agendamento> listarTodos() {
        return agendamentoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Agendamento buscarPorId(Long id) {
        return agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado com id: " + id));
    }

    @Override
    @Transactional
    public Agendamento salvar(Agendamento agendamento) {
        if (agendamento == null) {
            throw new IllegalArgumentException("Agendamento não pode ser nulo");
        }

        if (agendamento.getTurma() == null) {
            throw new IllegalArgumentException("Turma do agendamento é obrigatória");
        }

        if (agendamento.getProfessor() == null) {
            throw new IllegalArgumentException("Professor do agendamento é obrigatório");
        }

        if (agendamento.getData() == null) {
            throw new IllegalArgumentException("Data do agendamento é obrigatória");
        }

        if (agendamento.getHora() == null) {
            throw new IllegalArgumentException("Hora do agendamento é obrigatória");
        }

        Turma turma = turmaRepository.findById(agendamento.getTurma().getId())
                .orElseThrow(() -> new EntityNotFoundException("Turma não encontrada"));

        if (turma.getStatus() != null && "CANCELADA".equalsIgnoreCase(turma.getStatus())) {
            throw new IllegalStateException("Não é possível agendar em turma cancelada");
        }

        return agendamentoRepository.save(agendamento);
    }

    @Override
    @Transactional
    public Agendamento atualizar(Long id, Agendamento agendamento) {
        Agendamento atual = buscarPorId(id);

        if (agendamento.getData() != null) {
            atual.setData(agendamento.getData());
        }
        if (agendamento.getHora() != null) {
            atual.setHora(agendamento.getHora());
        }
        if (agendamento.getHoraTermino() != null) {
            atual.setHoraTermino(agendamento.getHoraTermino());
        }
        if (agendamento.getLocal() != null) {
            atual.setLocal(agendamento.getLocal());
        }
        if (agendamento.getDescricao() != null) {
            atual.setDescricao(agendamento.getDescricao());
        }
        if (agendamento.getStatus() != null) {
            atual.setStatus(agendamento.getStatus());
        }
        if (agendamento.getNivel() != null) {
            atual.setNivel(agendamento.getNivel());
        }
        if (agendamento.getTurma() != null) {
            atual.setTurma(agendamento.getTurma());
        }
        if (agendamento.getProfessor() != null) {
            atual.setProfessor(agendamento.getProfessor());
        }

        return agendamentoRepository.save(atual);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!agendamentoRepository.existsById(id)) {
            throw new EntityNotFoundException("Agendamento não encontrado com id: " + id);
        }
        agendamentoRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agendamento> buscarPorData(LocalDate data) {
        return agendamentoRepository.findByData(data);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agendamento> buscarPorNivel(Agendamento.Nivel nivel) {
        return agendamentoRepository.findByNivel(nivel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agendamento> listarFuturos() {
        return agendamentoRepository.buscarAgendamentosFuturos();
    }
}