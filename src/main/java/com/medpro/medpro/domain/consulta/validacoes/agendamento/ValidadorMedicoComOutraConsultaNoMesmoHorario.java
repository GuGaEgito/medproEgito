package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.ConsultaRepository;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

/**
 * Regra: um mesmo médico não pode ter duas consultas na mesma data/hora.
 * Consultas canceladas liberam o horário.
 */
@Component
public class ValidadorMedicoComOutraConsultaNoMesmoHorario implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorMedicoComOutraConsultaNoMesmoHorario(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() == null) {
            return;
        }

        var ocupado = repository.existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(dados.idMedico(), dados.data());
        if (ocupado) {
            throw new ValidacaoException("Médico já possui outra consulta agendada nessa data/hora");
        }
    }
}
