package com.example.futvolei.controller;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.servico.AlunoServico;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/alunos")
public class CadastroController {

    @Autowired
    private AlunoServico servico;  // ✅ Interface, não implementação

    /**
     * Lista todos os alunos
     */
    @GetMapping
    public String mostraFormularioAluno(Model model) {
        model.addAttribute("alunos", servico.listarAlunos());
        return "listaaluno";
    }

    /**
     * Mostra formulário para criar novo aluno
     */
    @GetMapping("/cadastro")
    public String criarAluno(Model model) {
        model.addAttribute("aluno", new Aluno());  // ✅ Objeto vazio para form
        return "formaluno";
    }

    /**
     * Salva novo aluno
     */
    @PostMapping
    public String guardarAluno(@Valid @ModelAttribute("aluno") Aluno aluno,  // ✅ @Valid para validação
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("alunos", servico.listarAluno());
            return "formaluno";  // ✅ Volta com erros
        }

        try {
            servico.guardarAluno(aluno);
            return "redirect:/alunos";
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            return "formaluno";
        }
    }

    /**
     * Mostra formulário de edição com dados do aluno
     */
    @GetMapping("/editar/{id}")  // ✅ {id} no path!
    public String editarAluno(@PathVariable("id") Long id, Model model) {
        try {
            Aluno aluno = servico.obterAlunoPorId(id);
            model.addAttribute("aluno", aluno);  // ✅ Passa aluno para form
            return "formaluno";  // ✅ Form de edição
        } catch (Exception e) {
            model.addAttribute("erro", "Aluno não encontrado");
            return "redirect:/alunos";
        }
    }

    /**
     * Atualiza aluno existente
     */
    @PostMapping("/atualizar/{id}")
    public String atualizarAluno(@PathVariable("id") Long id,
                                 @Valid @ModelAttribute("aluno") Aluno aluno,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("aluno", aluno);
            return "formaluno";
        }

        try {
            aluno.setIdAluno(id);
            servico.atualizarAluno(id, aluno);  // ✅ Método de atualização
            return "redirect:/alunos";
        } catch (Exception e) {
            model.addAttribute("erro", e.getMessage());
            return "formaluno";
        }
    }

    /**
     * Deleta aluno - agora com POST/DELETE
     */
    @DeleteMapping("/{id}")  // ✅ DELETE, não GET!
    public String eliminarAluno(@PathVariable("id") Long id) {
        try {
            servico.eliminarAluno(id);
            return "redirect:/alunos";
        } catch (Exception e) {
            return "redirect:/alunos?erro=" + e.getMessage();
        }
    }

    /**
     * Método POST alternativo para delete (HTML não suporta DELETE nativamente)
     */
    @PostMapping("/deletar/{id}")
    public String deletarAlunoPorForm(@PathVariable("id") Long id) {
        return eliminarAluno(id);
    }
}