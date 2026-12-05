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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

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

        if (agendamento.estaNoPassado()) {
            throw new IllegalArgumentException("Não é possível agendar uma aula no passado");
        }
        validarHorarios(agendamento);
        verificarConflitos(agendamento, null);

        return agendamentoRepository.save(agendamento);
    }

    @Override
    @Transactional
    public Agendamento atualizar(Long id, Agendamento agendamento) {
        Agendamento atual = buscarPorId(id);
        LocalDateTime antes = LocalDateTime.of(atual.getData(), atual.getHora());

        if (agendamento.getData() != null) {
            atual.setData(agendamento.getData());
        }
        if (agendamento.getHora() != null) {
            atual.setHora(agendamento.getHora());
        }
        if (agendamento.getLocal() != null) {
            atual.setLocal(agendamento.getLocal());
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
        // Campos opcionais: o que vier vazio é apagado
        atual.setHoraTermino(agendamento.getHoraTermino());
        atual.setDescricao(agendamento.getDescricao());
        atual.setCapacidade(agendamento.getCapacidade());
        atual.setAluno(agendamento.getAluno());

        // Só reclama de data passada se a data/hora foi trocada
        if (!LocalDateTime.of(atual.getData(), atual.getHora()).equals(antes) && atual.estaNoPassado()) {
            throw new IllegalArgumentException("Não é possível mover a aula para uma data no passado");
        }
        validarHorarios(atual);
        verificarConflitos(atual, id);

        return agendamentoRepository.save(atual);
    }

    @Override
    @Transactional
    public Agendamento confirmar(Long id) {
        Agendamento agendamento = buscarPorId(id);
        agendamento.confirmar();
        return agendamentoRepository.save(agendamento);
    }

    @Override
    @Transactional
    public Agendamento cancelar(Long id) {
        Agendamento agendamento = buscarPorId(id);
        agendamento.cancelar();
        return agendamentoRepository.save(agendamento);
    }

    /** A hora de término, se informada, precisa ser depois da hora de início. */
    private void validarHorarios(Agendamento agendamento) {
        if (agendamento.getHoraTermino() != null && !agendamento.getHoraTermino().isAfter(agendamento.getHora())) {
            throw new IllegalArgumentException("A hora de término precisa ser depois da hora de início");
        }
    }

    /**
     * Não deixa marcar duas aulas (não canceladas) no mesmo dia e horário
     * na mesma quadra ou com o mesmo professor.
     */
    private void verificarConflitos(Agendamento agendamento, Long idIgnorado) {
        if ("CANCELADO".equals(agendamento.getStatus())) {
            return;
        }
        for (Agendamento outro : agendamentoRepository.findByData(agendamento.getData())) {
            if (Objects.equals(outro.getId(), idIgnorado) || "CANCELADO".equals(outro.getStatus())
                    || !outro.getHora().equals(agendamento.getHora())) {
                continue;
            }
            if (outro.getLocal() != null && outro.getLocal().equalsIgnoreCase(agendamento.getLocal())) {
                throw new IllegalArgumentException("Já existe uma aula na " + outro.getLocal() + " nesse dia e horário");
            }
            if (outro.getProfessor() != null && agendamento.getProfessor() != null
                    && outro.getProfessor().getId().equals(agendamento.getProfessor().getId())) {
                throw new IllegalArgumentException(outro.getProfessor().getNomeCompleto()
                        + " já tem uma aula nesse dia e horário");
            }
        }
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
