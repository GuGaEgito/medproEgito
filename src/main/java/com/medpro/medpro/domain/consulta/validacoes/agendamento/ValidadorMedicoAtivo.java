package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import com.medpro.medpro.domain.medico.MedicoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Regra: médico inativo não pode ter consulta agendada.
 * Sem médico informado não há o que validar: o sorteio só escolhe médicos ativos.
 */
@Component
public class ValidadorMedicoAtivo implements ValidadorAgendamentoDeConsulta {

    private final MedicoRepository repository;

    public ValidadorMedicoAtivo(MedicoRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var ativo = repository.findAtivoById(dados.idMedico());
        if (ativo == null) {
            throw new EntityNotFoundException("Médico não encontrado");
        }
        if (!ativo) {
            throw new ValidacaoException("Consulta não pode ser agendada com médico inativo");
        }
    }
}
