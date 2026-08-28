package com.example.futvolei.servico.impl;

import com.example.futvolei.model.Professor;
import com.example.futvolei.repository.ProfessorRepository;
import com.example.futvolei.servico.ProfessorServico;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfessorServicoImpl implements ProfessorServico {

    private final ProfessorRepository professorRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorServicoImpl(ProfessorRepository professorRepository, PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Professor> listarProfessores() {
        return professorRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Professor buscarPorId(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Professor não encontrado com id: " + id));
    }

    @Override
    @Transactional
    public Professor salvar(Professor professor) {
        if (professor == null) {
            throw new IllegalArgumentException("Professor não pode ser nulo");
        }

        if (cpfJaExiste(professor.getCpf())) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        if (emailJaExiste(professor.getEmail())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        if (professor.getSenha() != null && !professor.getSenha().startsWith("$2a$")) {
            professor.setSenha(passwordEncoder.encode(professor.getSenha()));
        }

        return professorRepository.save(professor);
    }

    @Override
    @Transactional
    public Professor atualizar(Long id, Professor professor) {
        Professor atual = buscarPorId(id);

        if (professor.getNomeCompleto() != null) {
            atual.setNomeCompleto(professor.getNomeCompleto());
        }
        if (professor.getCpf() != null) {
            atual.setCpf(professor.getCpf());
        }
        if (professor.getEmail() != null) {
            atual.setEmail(professor.getEmail());
        }
        if (professor.getTelefone() != null) {
            atual.setTelefone(professor.getTelefone());
        }
        if (professor.getEspecialidade() != null) {
            atual.setEspecialidade(professor.getEspecialidade());
        }
        if (professor.getStatus() != null) {
            atual.setStatus(professor.getStatus());
        }
        if (professor.getSenha() != null && !professor.getSenha().isBlank()) {
            atual.setSenha(passwordEncoder.encode(professor.getSenha()));
        }

        return professorRepository.save(atual);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!professorRepository.existsById(id)) {
            throw new EntityNotFoundException("Professor não encontrado com id: " + id);
        }
        professorRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean cpfJaExiste(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return false;
        }
        return professorRepository.existsByCpf(cpf);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailJaExiste(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return professorRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Professor> buscarPorEspecialidade(String especialidade) {
        return professorRepository.findByEspecialidade(especialidade);
    }
}