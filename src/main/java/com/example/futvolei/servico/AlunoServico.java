package com.example.futvolei.servico;

import com.example.futvolei.model.Aluno;

import java.util.List;

public interface AlunoServico {

        List<Aluno> listarAlunos();

        Aluno buscarPorId(Long id);

        Aluno salvar(Aluno aluno);

        Aluno atualizar(Long id, Aluno aluno);

        void deletar(Long id);

        boolean cpfJaExiste(String cpf);

        boolean emailJaExiste(String email);
}
