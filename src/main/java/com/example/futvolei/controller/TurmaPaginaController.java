package com.example.futvolei.controller;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Turma;
import com.example.futvolei.servico.AlunoServico;
import com.example.futvolei.servico.ProfessorServico;
import com.example.futvolei.servico.TurmaServico;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

/**
 * Telas de turmas (Thymeleaf). A API REST continua em TurmaController (/api/turmas).
 */
@Controller
@RequestMapping("/turmas")
public class TurmaPaginaController {

    private final TurmaServico turmaServico;
    private final ProfessorServico professorServico;
    private final AlunoServico alunoServico;

    public TurmaPaginaController(TurmaServico turmaServico, ProfessorServico professorServico,
                                 AlunoServico alunoServico) {
        this.turmaServico = turmaServico;
        this.professorServico = professorServico;
        this.alunoServico = alunoServico;
    }

    /** Dados que os formulários de turma precisam (selects). */
    private void opcoesDoFormulario(Model model) {
        model.addAttribute("professores", professorServico.listarProfessores());
        model.addAttribute("niveis", Turma.Nivel.values());
        model.addAttribute("diasSemana", Turma.DiaSemana.values());
        model.addAttribute("statusOpcoes", List.of("ATIVA", "PAUSADA", "CANCELADA", "FINALIZADA"));
    }

    @GetMapping
    public String listar(Model model) {
        List<Turma> turmas = turmaServico.listarTodas().stream()
                .sorted(Comparator.comparing(Turma::getDiaSemana).thenComparing(Turma::getHorario))
                .toList();
        model.addAttribute("turmas", turmas);
        return "turmas";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("turma", new Turma());
        opcoesDoFormulario(model);
        return "formturma";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("turma") Turma turma, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            opcoesDoFormulario(model);
            return "formturma";
        }
        try {
            Turma salva = turmaServico.salvar(turma);
            redirect.addFlashAttribute("sucesso", "Turma criada com sucesso!");
            return "redirect:/turmas/" + salva.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("erro", e.getMessage());
            opcoesDoFormulario(model);
            return "formturma";
        }
    }

    /** Detalhe da turma: dados, vagas e alunos matriculados. */
    @GetMapping("/{id}")
    public String detalhe(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Turma turma;
        try {
            turma = turmaServico.buscarPorId(id);
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Turma não encontrada");
            return "redirect:/turmas";
        }

        List<Aluno> matriculados = turma.getAlunos().stream()
                .sorted(Comparator.comparing(Aluno::getNomeCompleto))
                .toList();
        // Só alunos ativos que ainda não estão na turma podem ser matriculados
        List<Aluno> disponiveis = alunoServico.listarAlunos().stream()
                .filter(a -> "ATIVO".equals(a.getStatus()))
                .filter(a -> matriculados.stream().noneMatch(m -> m.getId().equals(a.getId())))
                .sorted(Comparator.comparing(Aluno::getNomeCompleto))
                .toList();

        model.addAttribute("turma", turma);
        model.addAttribute("matriculados", matriculados);
        model.addAttribute("disponiveis", disponiveis);
        return "turma-detalhe";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("turma", turmaServico.buscarPorId(id));
            opcoesDoFormulario(model);
            return "formturma";
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Turma não encontrada");
            return "redirect:/turmas";
        }
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("turma") Turma turma,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        turma.setId(id);
        if (result.hasErrors()) {
            opcoesDoFormulario(model);
            return "formturma";
        }
        Turma atual = turmaServico.buscarPorId(id);
        if (turma.getCapacidade() < atual.getAlunosMatriculados()) {
            model.addAttribute("erro", "A capacidade não pode ser menor que o número de alunos matriculados ("
                    + atual.getAlunosMatriculados() + ").");
            opcoesDoFormulario(model);
            return "formturma";
        }
        turmaServico.atualizar(id, turma);
        redirect.addFlashAttribute("sucesso", "Turma atualizada com sucesso!");
        return "redirect:/turmas/" + id;
    }

    @PostMapping("/deletar/{id}")
    public String deletar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            turmaServico.deletar(id);
            redirect.addFlashAttribute("sucesso", "Turma excluída.");
        } catch (Exception e) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir a turma: " + e.getMessage());
        }
        return "redirect:/turmas";
    }

    @PostMapping("/{id}/matricular")
    public String matricular(@PathVariable Long id, @RequestParam(required = false) Long alunoId,
                             RedirectAttributes redirect) {
        if (alunoId == null) {
            redirect.addFlashAttribute("erro", "Escolha um aluno para matricular.");
            return "redirect:/turmas/" + id;
        }
        try {
            turmaServico.matricularAluno(id, alunoId);
            redirect.addFlashAttribute("sucesso", "Aluno matriculado!");
        } catch (IllegalStateException | EntityNotFoundException e) {
            // turma cheia, aluno já matriculado, aluno inexistente
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/turmas/" + id;
    }

    @PostMapping("/{id}/remover/{alunoId}")
    public String remover(@PathVariable Long id, @PathVariable Long alunoId, RedirectAttributes redirect) {
        try {
            turmaServico.removerAluno(id, alunoId);
            redirect.addFlashAttribute("sucesso", "Aluno removido da turma.");
        } catch (IllegalStateException | EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/turmas/" + id;
    }
}
