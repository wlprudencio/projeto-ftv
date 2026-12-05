package com.example.futvolei.controller;

import com.example.futvolei.model.Professor;
import com.example.futvolei.servico.ProfessorServico;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Telas de cadastro de professores.
 */
@Controller
@RequestMapping("/professores")
public class ProfessorPaginaController {

    /** Valor gravado no banco -> texto mostrado na tela. */
    public static final Map<String, String> ESPECIALIDADES = new LinkedHashMap<>();
    static {
        ESPECIALIDADES.put("INICIANTE", "Iniciantes");
        ESPECIALIDADES.put("INTERMEDIARIO", "Intermediário");
        ESPECIALIDADES.put("AVANCADO", "Avançado / competição");
        ESPECIALIDADES.put("TODOS", "Todos os níveis");
    }

    private final ProfessorServico servico;

    public ProfessorPaginaController(ProfessorServico servico) {
        this.servico = servico;
    }

    private void opcoesDoFormulario(Model model) {
        model.addAttribute("especialidades", ESPECIALIDADES);
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("professores", servico.listarProfessores().stream()
                .sorted(Comparator.comparing(Professor::getNomeCompleto))
                .toList());
        model.addAttribute("especialidades", ESPECIALIDADES);
        return "professores";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("professor", new Professor());
        opcoesDoFormulario(model);
        return "formprofessor";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("professor") Professor professor, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            opcoesDoFormulario(model);
            return "formprofessor";
        }
        try {
            servico.salvar(professor);
            redirect.addFlashAttribute("sucesso", "Professor cadastrado com sucesso!");
            return "redirect:/professores";
        } catch (IllegalArgumentException e) {
            // CPF ou email já cadastrados
            model.addAttribute("erro", e.getMessage());
            opcoesDoFormulario(model);
            return "formprofessor";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            Professor professor = servico.buscarPorId(id);
            professor.setSenha(null); // não exibe o hash da senha no formulário
            model.addAttribute("professor", professor);
            opcoesDoFormulario(model);
            return "formprofessor";
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Professor não encontrado");
            return "redirect:/professores";
        }
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("professor") Professor professor,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        professor.setId(id);

        // Na edição a senha é opcional: em branco mantém a senha atual
        boolean soFaltaSenha = professor.getSenha() == null
                && result.getErrorCount() == 1 && result.hasFieldErrors("senha");
        if (result.hasErrors() && !soFaltaSenha) {
            opcoesDoFormulario(model);
            return "formprofessor";
        }

        try {
            servico.atualizar(id, professor);
            redirect.addFlashAttribute("sucesso", "Professor atualizado com sucesso!");
            return "redirect:/professores";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            opcoesDoFormulario(model);
            return "formprofessor";
        }
    }

    @PostMapping("/deletar/{id}")
    public String deletar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            servico.deletar(id);
            redirect.addFlashAttribute("sucesso", "Professor excluído.");
        } catch (IllegalStateException | EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/professores";
    }
}
