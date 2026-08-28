package com.example.futvolei.controller;

import com.example.futvolei.model.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    /**
     * Página inicial (home)
     */
    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");
        if (usuario != null) {
            model.addAttribute("usuario", usuario);
        }
        return "index";  // ✅ Sem a barra inicial
    }

    /**
     * Página home (dashboard)
     */
    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        try {
            Usuario usuario = (Usuario) session.getAttribute("usuarioLogado");

            if (usuario == null) {
                logger.warn("Tentativa de acesso a /home sem autenticação");
                return "redirect:/auth/login";  // ✅ Redireciona se não autenticado
            }

            model.addAttribute("usuario", usuario);
            logger.info("Usuário {} acessou home", usuario.getEmail());
            return "home";  // ✅ Sem a barra inicial
        } catch (Exception e) {
            logger.error("Erro ao carregar página home", e);
            return "redirect:/auth/login";
        }
    }

    /**
     * Página de sobre
     */
    @GetMapping("/sobre")  // ✅ Novo
    public String sobre() {
        return "sobre";
    }

    /**
     * Página de contato
     */
    @GetMapping("/contato")  // ✅ Novo
    public String contato() {
        return "contato";
    }

    /**
     * Página de erro 404
     */
    @GetMapping("/erro")  // ✅ Novo
    public String erro() {
        return "erro";
    }
}