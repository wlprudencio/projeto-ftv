package com.example.futvolei.controller;

import com.example.futvolei.model.Agendamento;
import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Professor;
import com.example.futvolei.model.Turma;
import com.example.futvolei.servico.AgendamentoServico;
import com.example.futvolei.servico.AlunoServico;
import com.example.futvolei.servico.ProfessorServico;
import com.example.futvolei.servico.TurmaServico;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/**
 * Telas de agendamentos (aulas marcadas). A API REST continua em AgendamentoController (/api/agendamentos).
 */
@Controller
@RequestMapping("/agendamentos")
public class AgendamentoPaginaController {

    private static final List<String> STATUS = List.of("AGENDADO", "CONFIRMADO", "CANCELADO", "CONCLUIDO");

    private final AgendamentoServico agendamentoServico;
    private final TurmaServico turmaServico;
    private final ProfessorServico professorServico;
    private final AlunoServico alunoServico;
    private final Validator validator;

    public AgendamentoPaginaController(AgendamentoServico agendamentoServico, TurmaServico turmaServico,
                                       ProfessorServico professorServico, AlunoServico alunoServico,
                                       Validator validator) {
        this.agendamentoServico = agendamentoServico;
        this.turmaServico = turmaServico;
        this.professorServico = professorServico;
        this.alunoServico = alunoServico;
        this.validator = validator;
    }

    /** Dados que o formulário precisa (selects). */
    private void opcoesDoFormulario(Model model) {
        model.addAttribute("turmas", turmaServico.listarTodas().stream()
                .filter(t -> !"CANCELADA".equals(t.getStatus()))
                .sorted(Comparator.comparing(Turma::getNome))
                .toList());
        model.addAttribute("professores", professorServico.listarProfessores().stream()
                .sorted(Comparator.comparing(Professor::getNomeCompleto))
                .toList());
        model.addAttribute("alunos", alunoServico.listarAlunos().stream()
                .filter(a -> "ATIVO".equals(a.getStatus()))
                .sorted(Comparator.comparing(Aluno::getNomeCompleto))
                .toList());
        model.addAttribute("niveis", Agendamento.Nivel.values());
        model.addAttribute("statusOpcoes", STATUS);
    }

    /**
     * Campos que podem ficar em branco no formulário são completados com os dados da turma:
     * professor, nível e local.
     */
    private void completarComDadosDaTurma(Agendamento agendamento) {
        Turma turma = agendamento.getTurma();
        if (turma == null) {
            return;
        }
        if (agendamento.getProfessor() == null) {
            agendamento.setProfessor(turma.getProfessor());
        }
        if (agendamento.getNivel() == null) {
            agendamento.setNivel(Agendamento.Nivel.daTurma(turma.getNivel()));
        }
        if (agendamento.getLocal() == null) {
            agendamento.setLocal(turma.getLocal());
        }
    }

    /** Valida depois de completar com os dados da turma (por isso não usa @Valid no parâmetro). */
    private void validar(Agendamento agendamento, BindingResult result) {
        for (ConstraintViolation<Agendamento> v : validator.validate(agendamento)) {
            String campo = v.getPropertyPath().toString();
            if (!result.hasFieldErrors(campo)) {
                result.rejectValue(campo, "invalido", v.getMessage());
            }
        }
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "proximos") String filtro, Model model) {
        List<Agendamento> agendamentos = "todos".equals(filtro)
                ? agendamentoServico.listarTodos().stream()
                    .sorted(Comparator.comparing(Agendamento::getData).thenComparing(Agendamento::getHora).reversed())
                    .toList()
                : agendamentoServico.listarFuturos();
        model.addAttribute("agendamentos", agendamentos);
        model.addAttribute("filtro", "todos".equals(filtro) ? "todos" : "proximos");
        model.addAttribute("hoje", LocalDate.now());
        return "agendamentos";
    }

    @GetMapping("/novo")
    public String novo(@RequestParam(required = false) Long turmaId, Model model) {
        Agendamento agendamento = new Agendamento();
        if (turmaId != null) {
            try {
                agendamento.setTurma(turmaServico.buscarPorId(turmaId));
            } catch (EntityNotFoundException ignorada) {
                // turma inexistente: o formulário abre sem turma escolhida
            }
        }
        model.addAttribute("agendamento", agendamento);
        opcoesDoFormulario(model);
        return "formagendamento";
    }

    @PostMapping
    public String salvar(@ModelAttribute("agendamento") Agendamento agendamento, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        completarComDadosDaTurma(agendamento);
        validar(agendamento, result);
        if (result.hasErrors()) {
            opcoesDoFormulario(model);
            return "formagendamento";
        }
        try {
            agendamentoServico.salvar(agendamento);
            redirect.addFlashAttribute("sucesso", "Aula agendada com sucesso!");
            return "redirect:/agendamentos";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            opcoesDoFormulario(model);
            return "formagendamento";
        }
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("agendamento", agendamentoServico.buscarPorId(id));
            opcoesDoFormulario(model);
            return "formagendamento";
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Agendamento não encontrado");
            return "redirect:/agendamentos";
        }
    }

    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Long id, @ModelAttribute("agendamento") Agendamento agendamento,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        agendamento.setId(id);
        completarComDadosDaTurma(agendamento);
        validar(agendamento, result);
        if (result.hasErrors()) {
            opcoesDoFormulario(model);
            return "formagendamento";
        }
        try {
            agendamentoServico.atualizar(id, agendamento);
            redirect.addFlashAttribute("sucesso", "Agendamento atualizado com sucesso!");
            return "redirect:/agendamentos";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("erro", e.getMessage());
            opcoesDoFormulario(model);
            return "formagendamento";
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", "Agendamento não encontrado");
            return "redirect:/agendamentos";
        }
    }

    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            agendamentoServico.confirmar(id);
            redirect.addFlashAttribute("sucesso", "Aula confirmada.");
        } catch (IllegalStateException | EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos";
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            agendamentoServico.cancelar(id);
            redirect.addFlashAttribute("sucesso", "Aula cancelada.");
        } catch (IllegalStateException | EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos";
    }

    @PostMapping("/deletar/{id}")
    public String deletar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            agendamentoServico.deletar(id);
            redirect.addFlashAttribute("sucesso", "Agendamento excluído.");
        } catch (EntityNotFoundException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agendamentos";
    }
}
