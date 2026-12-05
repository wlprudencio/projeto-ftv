package com.example.futvolei.servico.impl;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Turma;
import com.example.futvolei.repository.AlunoRepository;
import com.example.futvolei.servico.AlunoServico;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class AlunoServicoImpl implements AlunoServico {

    private final AlunoRepository alunoRepository;
    private final PasswordEncoder passwordEncoder;

    public AlunoServicoImpl(AlunoRepository alunoRepository, PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Aluno> listarAlunos() {
        return alunoRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com id: " + id));
    }

    @Override
    @Transactional
    public Aluno salvar(Aluno aluno) {
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não pode ser nulo");
        }

        if (cpfJaExiste(aluno.getCpf())) {
            throw new IllegalArgumentException("CPF já cadastrado");
        }

        if (emailJaExiste(aluno.getEmail())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        if (aluno.getSenha() != null && !aluno.getSenha().startsWith("$2a$")) {
            aluno.setSenha(passwordEncoder.encode(aluno.getSenha()));
        }

        return alunoRepository.save(aluno);
    }

    @Override
    @Transactional
    public Aluno atualizar(Long id, Aluno aluno) {
        Aluno atual = buscarPorId(id);

        if (aluno.getNomeCompleto() != null) {
            atual.setNomeCompleto(aluno.getNomeCompleto());
        }
        if (aluno.getCpf() != null) {
            atual.setCpf(aluno.getCpf());
        }
        if (aluno.getEmail() != null) {
            atual.setEmail(aluno.getEmail());
        }
        if (aluno.getTelefone() != null) {
            atual.setTelefone(aluno.getTelefone());
        }
        if (aluno.getEndereco() != null) {
            atual.setEndereco(aluno.getEndereco());
        }
        if (aluno.getStatus() != null) {
            atual.setStatus(aluno.getStatus());
        }
        if (aluno.getSenha() != null && !aluno.getSenha().isBlank()) {
            atual.setSenha(passwordEncoder.encode(aluno.getSenha()));
        }

        return alunoRepository.save(atual);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        Aluno aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com id: " + id));
        // A matrícula fica na tabela da turma (turma_alunos): tira o aluno das turmas antes de excluir,
        // senão o banco recusa a exclusão.
        for (Turma turma : new ArrayList<>(aluno.getTurmas())) {
            turma.getAlunos().remove(aluno);
        }
        aluno.getTurmas().clear();
        alunoRepository.delete(aluno);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean cpfJaExiste(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return false;
        }
        return alunoRepository.existsByCpf(cpf);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailJaExiste(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return alunoRepository.existsByEmail(email);
    }
}