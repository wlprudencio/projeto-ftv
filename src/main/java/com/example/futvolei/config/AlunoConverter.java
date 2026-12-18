package com.example.futvolei.config;

import com.example.futvolei.model.Aluno;
import com.example.futvolei.repository.AlunoRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/**
 * Converte o id escolhido no <select> de aluno do formulário de agendamento na entidade Aluno.
 * O aluno é opcional (aula particular ou experimental): id vazio vira null.
 */
@Component
public class AlunoConverter implements Converter<String, Aluno> {

    private final AlunoRepository alunoRepository;

    public AlunoConverter(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    @Override
    public Aluno convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        try {
            return alunoRepository.findById(Long.valueOf(id)).orElse(null);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
