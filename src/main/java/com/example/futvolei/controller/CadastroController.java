package com.example.futvolei.controller;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.servico.AlunoServico;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/alunos")
public class CadastroController {

    private final AlunoServico servico;

    public CadastroController(AlunoServico servico) {
        this.servico = servico;
    }

    /**
     * Lista todos os alunos
     */
    @GetMapping
    public String listarAlunos(Model model) {
        model.addAttribute("alunos", servico.listarAlunos());
        return "listaaluno";
    }

    /**
     * Mostra formulário para criar novo aluno
     */
    @GetMapping("/cadastro")
    public String novoAluno(Model model) {
        model.addAttribute("aluno", new Aluno());
        return "formaluno";
    }

    /**
     * Salva novo aluno
     */
    @PostMapping
    public String salvarAluno(@Valid @ModelAttribute("aluno") Aluno aluno,
                              BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "formaluno";
        }

        try {
            servico.salvar(aluno);
            redirect.addFlashAttribute("sucesso", "Aluno cadastrado com sucesso!");
            return "redirect:/alunos";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "formaluno";
        }
    }

    /**
     * Mostra formulário de edição com dados do aluno
     */
    @GetMapping("/editar/{id}")
    public String editarAluno(@PathVariable("id") Long id, Model model, RedirectAttributes redirect) {
        try {
            Aluno aluno = servico.buscarPorId(id);
            aluno.setSenha(null); // não exibe o hash da senha no formulário
            model.addAttribute("aluno", aluno);
            return "formaluno";
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Aluno não encontrado");
            return "redirect:/alunos";
        }
    }

    /**
     * Atualiza aluno existente
     */
    @PostMapping("/atualizar/{id}")
    public String atualizarAluno(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("aluno") Aluno aluno,
                                 BindingResult result, Model model, RedirectAttributes redirect) {
        aluno.setId(id);

        // Na edição a senha é opcional: em branco mantém a senha atual
        boolean soFaltaSenha = aluno.getSenha() == null
                && result.getErrorCount() == 1 && result.hasFieldErrors("senha");
        if (result.hasErrors() && !soFaltaSenha) {
            return "formaluno";
        }

        try {
            servico.atualizar(id, aluno);
            redirect.addFlashAttribute("sucesso", "Aluno atualizado com sucesso!");
            return "redirect:/alunos";
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            model.addAttribute("erro", e.getMessage());
            return "formaluno";
        }
    }

    /**
     * Exclui aluno (formulários HTML só enviam GET/POST)
     */
    @PostMapping("/deletar/{id}")
    public String deletarAluno(@PathVariable("id") Long id, RedirectAttributes redirect) {
        try {
            servico.deletar(id);
            redirect.addFlashAttribute("sucesso", "Aluno excluído.");
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/alunos";
    }
}
