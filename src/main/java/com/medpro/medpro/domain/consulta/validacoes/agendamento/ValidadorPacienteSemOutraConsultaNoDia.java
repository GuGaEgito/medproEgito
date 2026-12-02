package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.ConsultaRepository;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

/**
 * Regra: um mesmo paciente não pode ter mais de uma consulta no mesmo dia.
 * Consultas canceladas não contam.
 */
@Component
public class ValidadorPacienteSemOutraConsultaNoDia implements ValidadorAgendamentoDeConsulta {

    private final ConsultaRepository repository;

    public ValidadorPacienteSemOutraConsultaNoDia(ConsultaRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var inicioDoDia = dados.data().toLocalDate().atStartOfDay();
        var fimDoDia = inicioDoDia.plusDays(1).minusNanos(1000);

        var possuiOutraConsulta = repository.existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(
                dados.idPaciente(), inicioDoDia, fimDoDia);

        if (possuiOutraConsulta) {
            throw new ValidacaoException("Paciente já possui uma consulta agendada nesse dia");
        }
    }
}
