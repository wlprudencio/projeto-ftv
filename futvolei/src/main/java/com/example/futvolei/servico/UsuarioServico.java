package com.example.futvolei.servico;

import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Usuario;
import jakarta.validation.Valid;

import java.util.List;
import java.util.Optional;

public interface UsuarioServico {

    Usuario salvar(Usuario usuario);

    Usuario cadastrar(UsuarioDto dto);

    Usuario autenticar(String email, String senha);

    Optional<Usuario> buscarPorEmail(String email);

    boolean emailJaExiste(String email);

    List<Usuario> listarTodos();

    Usuario buscarPorId(Long id);

    Usuario atualizar(Long id, Usuario usuario);

    void deletar(Long id);

    void registrar(@Valid UsuarioDto usuarioDto);
}