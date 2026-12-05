package com.example.futvolei.servico;

import com.example.futvolei.model.Agendamento;

import java.time.LocalDate;
import java.util.List;

public interface AgendamentoServico {

    List<Agendamento> listarTodos();

    Agendamento buscarPorId(Long id);

    Agendamento salvar(Agendamento agendamento);

    Agendamento atualizar(Long id, Agendamento agendamento);

    void deletar(Long id);

    List<Agendamento> buscarPorData(LocalDate data);

    List<Agendamento> buscarPorNivel(Agendamento.Nivel nivel);

    List<Agendamento> listarFuturos();
}