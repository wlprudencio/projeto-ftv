package com.example.futvolei.controller;

import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Usuario;
import com.example.futvolei.servico.UsuarioServico;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")  // ✅ Namespace para auth
public class UsuarioController {

	private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

	@Autowired
	private UsuarioServico servico;

	/**
	 * Mostra página de login
	 */
	@GetMapping("/login")
	public String usuarioLogin(Model model) {
		model.addAttribute("usuarioDto", new UsuarioDto());
		return "loginusuario";
	}

	/**
	 * Valida login do usuário
	 */
	@PostMapping("/login")  // ✅ Implementado!
	public String validarUsuario(@Valid @ModelAttribute("usuarioDto") UsuarioDto usuarioDto,
								 BindingResult result, Model model, HttpSession session) {
		if (result.hasErrors()) {
			logger.warn("Erro de validação no login");
			return "loginusuario";
		}

		try {
			// ✅ Autenticar usuário
			Usuario usuario = servico.autenticar(usuarioDto.getEmail(), usuarioDto.getSenha());

			// ✅ Guardar em sessão
			session.setAttribute("usuarioLogado", usuario);
			logger.info("Usuário {} autenticado com sucesso", usuario.getEmail());

			return "redirect:/home";
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", "Email ou senha incorretos");
			logger.warn("Falha na autenticação: {}", e.getMessage());
			return "loginusuario";
		} catch (Exception e) {
			model.addAttribute("erro", "Erro ao fazer login: " + e.getMessage());
			logger.error("Erro na autenticação", e);
			return "loginusuario";
		}
	}

	/**
	 * Mostra página de registro/cadastro
	 */
	@GetMapping("/registro")  // ✅ Novo!
	public String mostraFormularioRegistro(Model model) {
		model.addAttribute("usuarioDto", new UsuarioDto());
		return "registrousuario";
	}

	/**
	 * Registra novo usuário
	 */
	@PostMapping("/registro")  // ✅ Novo!
	public String registrarUsuario(@Valid @ModelAttribute("usuarioDto") UsuarioDto usuarioDto,
								   BindingResult result, Model model) {
		if (result.hasErrors()) {
			logger.warn("Erro de validação no registro");
			return "registrousuario";
		}

		try {
			// ✅ Validar se email já existe
			if (servico.emailJaExiste(usuarioDto.getEmail())) {
				model.addAttribute("erro", "Email já cadastrado");
				return "registrousuario";
			}

			servico.registrar(usuarioDto);
			logger.info("Usuário {} registrado com sucesso", usuarioDto.getEmail());

			model.addAttribute("sucesso", "Usuário registrado com sucesso! Faça login.");
			return "redirect:/auth/login";
		} catch (Exception e) {
			model.addAttribute("erro", "Erro ao registrar: " + e.getMessage());
			logger.error("Erro no registro", e);
			return "registrousuario";
		}
	}

	/**
	 * Logout do usuário
	 */
	@GetMapping("/logout")  // ✅ Novo!
	public String logout(HttpSession session) {
		session.invalidate();  // ✅ Limpa sessão
		logger.info("Usuário desconectado");
		return "redirect:/auth/login";
	}

	/**
	 * Página de perfil do usuário logado
	 */
	@GetMapping("/perfil")  // ✅ Bônus
	public String mostrarPerfil(HttpSession session, Model model) {
		Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

		if (usuario == null) {
			return "redirect:/auth/login";
		}

		model.addAttribute("usuario", usuario);
		return "perfilusuario";
	}
}