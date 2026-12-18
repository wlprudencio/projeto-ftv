package com.example.futvolei.config;

import com.example.futvolei.model.Professor;
import com.example.futvolei.repository.ProfessorRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converte o id escolhido no <select> de professor do formulário de turma na entidade Professor.
 * Id vazio ou inexistente vira null, e a validação @NotNull da Turma mostra o erro.
 */
@Component
public class ProfessorConverter implements Converter<String, Professor> {

    private final ProfessorRepository professorRepository;

    public ProfessorConverter(ProfessorRepository professorRepository) {
        this.professorRepository = professorRepository;
    }

    @Override
    public Professor convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        try {
            return professorRepository.findById(Long.valueOf(id)).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
