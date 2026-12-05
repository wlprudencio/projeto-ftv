package com.example.futvolei.config;

import com.example.futvolei.model.Turma;
import com.example.futvolei.repository.TurmaRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converte o id escolhido no <select> de turma do formulário de agendamento na entidade Turma.
 * Id vazio ou inexistente vira null, e a validação @NotNull do Agendamento mostra o erro.
 */
@Component
public class TurmaConverter implements Converter<String, Turma> {

    private final TurmaRepository turmaRepository;

    public TurmaConverter(TurmaRepository turmaRepository) {
        this.turmaRepository = turmaRepository;
    }

    @Override
    public Turma convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        try {
            return turmaRepository.findById(Long.valueOf(id)).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
