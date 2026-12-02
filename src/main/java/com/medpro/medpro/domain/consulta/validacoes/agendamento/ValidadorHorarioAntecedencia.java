package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Regra: a consulta deve ser agendada com antecedência mínima de 30 minutos.
 */
@Component
public class ValidadorHorarioAntecedencia implements ValidadorAgendamentoDeConsulta {

    private static final long ANTECEDENCIA_MINIMA_MINUTOS = 30;

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var agora = LocalDateTime.now();
        var minutos = Duration.between(agora, dados.data()).toMinutes();

        if (minutos < ANTECEDENCIA_MINIMA_MINUTOS) {
            throw new ValidacaoException("A consulta deve ser agendada com antecedência mínima de 30 minutos");
        }
    }
}
