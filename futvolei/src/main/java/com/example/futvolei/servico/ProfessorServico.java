package com.example.futvolei.servico;

import com.example.futvolei.model.Professor;

import java.util.List;

public interface ProfessorServico {

    List<Professor> listarProfessores();

    Professor buscarPorId(Long id);

    Professor salvar(Professor professor);

    Professor atualizar(Long id, Professor professor);

    void deletar(Long id);

    boolean cpfJaExiste(String cpf);

    boolean emailJaExiste(String email);

    List<Professor> buscarPorEspecialidade(String especialidade);
}