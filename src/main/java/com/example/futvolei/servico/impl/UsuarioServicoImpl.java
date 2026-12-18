package com.example.futvolei.servico.impl;

import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Usuario;
import com.example.futvolei.repository.UsuarioRepository;
import com.example.futvolei.servico.UsuarioServico;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServicoImpl implements UsuarioServico {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServicoImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public Usuario salvar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não pode ser nulo");
        }

        if (usuario.getSenha() != null && !usuario.getSenha().startsWith("$2a$")) {
            usuario.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public Usuario cadastrar(UsuarioDto dto) {
        if (dto == null) {
            throw new IllegalArgumentException("Dados do usuário não podem ser nulos");
        }

        if (dto.getSenha() == null || dto.getConfirmarSenha() == null) {
            throw new IllegalArgumentException("Senha e confirmação são obrigatórias");
        }

        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new IllegalArgumentException("As senhas não conferem");
        }

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email já cadastrado");
        }

        Usuario usuario = Usuario.builder()
                .email(dto.getEmail())
                .senha(passwordEncoder.encode(dto.getSenha()))
                .status("ATIVO")
                .role(Usuario.Role.USER)
                .dataCriacao(LocalDateTime.now())
                .build();

        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario autenticar(String email, String senha) {
        if (email == null || senha == null) {
            throw new IllegalArgumentException("Email e senha são obrigatórios");
        }

        // Mesma mensagem para usuário inexistente e senha errada: não revela quais emails existem
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));

        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new IllegalArgumentException("Credenciais inválidas");
        }

        return usuario;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailJaExiste(String email) {
        return usuarioRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado com id: " + id));
    }

    @Override
    @Transactional
    public Usuario atualizar(Long id, Usuario usuario) {
        Usuario atual = buscarPorId(id);

        atual.setEmail(usuario.getEmail() != null ? usuario.getEmail() : atual.getEmail());
        atual.setStatus(usuario.getStatus() != null ? usuario.getStatus() : atual.getStatus());
        atual.setRole(usuario.getRole() != null ? usuario.getRole() : atual.getRole());

        if (usuario.getSenha() != null && !usuario.getSenha().isBlank()) {
            atual.setSenha(passwordEncoder.encode(usuario.getSenha()));
        }

        return usuarioRepository.save(atual);
    }

    @Override
    @Transactional
    public void deletar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new EntityNotFoundException("Usuário não encontrado com id: " + id);
        }
        usuarioRepository.deleteById(id);
    }

}