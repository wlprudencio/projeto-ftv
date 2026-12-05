package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.repository.AgendamentoRepository;
import com.example.futvolei.repository.AlunoRepository;
import com.example.futvolei.repository.ProfessorRepository;
import com.example.futvolei.repository.TurmaRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;
    private final AgendamentoRepository agendamentoRepository;

    public HomeController(AlunoRepository alunoRepository, ProfessorRepository professorRepository,
                          TurmaRepository turmaRepository, AgendamentoRepository agendamentoRepository) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.turmaRepository = turmaRepository;
        this.agendamentoRepository = agendamentoRepository;
    }

    /**
     * Página inicial pública
     */
    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        model.addAttribute("usuario", session.getAttribute(LoginInterceptor.USUARIO_LOGADO));
        return "index";
    }

    /**
     * Painel do usuário logado (protegido pelo LoginInterceptor)
     */
    @GetMapping("/home")
    public String home(HttpSession session, Model model) {
        model.addAttribute("usuario", session.getAttribute(LoginInterceptor.USUARIO_LOGADO));
        model.addAttribute("totalAlunos", alunoRepository.count());
        model.addAttribute("totalProfessores", professorRepository.count());
        model.addAttribute("totalTurmas", turmaRepository.count());
        model.addAttribute("totalAgendamentos", agendamentoRepository.count());
        return "home";
    }

    /**
     * Lista de agendamentos (protegida pelo LoginInterceptor)
     */
    @GetMapping("/agendamentos")
    public String agendamentos(Model model) {
        model.addAttribute("agendamentos", agendamentoRepository.findAll());
        return "agendamentos";
    }

    @GetMapping("/sobre")
    public String sobre() {
        return "sobre";
    }

    @GetMapping("/contato")
    public String contato() {
        return "contato";
    }
}
