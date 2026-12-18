package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.LoginDto;
import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Usuario;
import com.example.futvolei.servico.UsuarioServico;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class UsuarioController {

	private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);

	private final UsuarioServico servico;

	public UsuarioController(UsuarioServico servico) {
		this.servico = servico;
	}

	/**
	 * Mostra página de login
	 */
	@GetMapping("/login")
	public String usuarioLogin(Model model) {
		model.addAttribute("loginDto", new LoginDto());
		return "loginusuario";
	}

	/**
	 * Valida login do usuário
	 */
	@PostMapping("/login")
	public String validarUsuario(@Valid @ModelAttribute("loginDto") LoginDto loginDto,
								 BindingResult result, Model model, HttpSession session) {
		if (result.hasErrors()) {
			return "loginusuario";
		}

		try {
			Usuario usuario = servico.autenticar(loginDto.getEmail(), loginDto.getSenha());
			session.setAttribute(LoginInterceptor.USUARIO_LOGADO, usuario);
			logger.info("Usuário {} autenticado com sucesso", usuario.getEmail());
			return "redirect:/home";
		} catch (IllegalArgumentException e) {
			model.addAttribute("erro", "Email ou senha incorretos");
			logger.warn("Falha na autenticação para {}", loginDto.getEmail());
			return "loginusuario";
		}
	}

	/**
	 * Mostra página de registro/cadastro
	 */
	@GetMapping("/registro")
	public String mostraFormularioRegistro(Model model) {
		model.addAttribute("usuarioDto", new UsuarioDto());
		return "registrousuario";
	}

	/**
	 * Registra novo usuário
	 */
	@PostMapping("/registro")
	public String registrarUsuario(@Valid @ModelAttribute("usuarioDto") UsuarioDto usuarioDto,
								   BindingResult result, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return "registrousuario";
		}

		try {
			servico.cadastrar(usuarioDto);
			logger.info("Usuário {} registrado com sucesso", usuarioDto.getEmail());
			redirect.addFlashAttribute("sucesso", "Usuário registrado com sucesso! Faça login.");
			return "redirect:/auth/login";
		} catch (IllegalArgumentException e) {
			// Email já cadastrado, senhas que não conferem etc.
			model.addAttribute("erro", e.getMessage());
			return "registrousuario";
		}
	}

	/**
	 * Logout do usuário
	 */
	@GetMapping("/logout")
	public String logout(HttpSession session, RedirectAttributes redirect) {
		session.invalidate();
		redirect.addFlashAttribute("sucesso", "Você saiu da sua conta.");
		return "redirect:/auth/login";
	}

	/**
	 * Página de perfil do usuário logado (protegida pelo LoginInterceptor)
	 */
	@GetMapping("/perfil")
	public String mostrarPerfil(HttpSession session, Model model) {
		model.addAttribute("usuario", session.getAttribute(LoginInterceptor.USUARIO_LOGADO));
		return "perfilusuario";
	}
}
