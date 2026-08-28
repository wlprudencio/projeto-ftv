package com.example.futvolei.servico;

import com.example.futvolei.model.Aluno;
import jakarta.validation.Valid;

import java.util.List;

public interface AlunoServico {

        List<Aluno> listarAlunos();

        Aluno buscarPorId(Long id);

        Aluno salvar(Aluno aluno);

        Aluno atualizar(Long id, Aluno aluno);

        void deletar(Long id);

        boolean cpfJaExiste(String cpf);

        boolean emailJaExiste(String email);

        Object listarAluno();

        Aluno obterAlunoPorId(Long id);

        void atualizarAluno(Long id, @Valid Aluno aluno);

        void eliminarAluno(Long id);

        void guardarAluno(@Valid Aluno aluno);
}