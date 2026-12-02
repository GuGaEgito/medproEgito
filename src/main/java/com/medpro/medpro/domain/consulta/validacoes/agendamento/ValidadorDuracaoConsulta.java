package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

/**
 * Regra: duração fixa de 1 hora por consulta.
 * A agenda é dividida em blocos de 1 hora, então a consulta precisa começar em hora cheia (ex.: 08:00, 09:00).
 */
@Component
public class ValidadorDuracaoConsulta implements ValidadorAgendamentoDeConsulta {

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();
        if (data.getMinute() != 0 || data.getSecond() != 0 || data.getNano() != 0) {
            throw new ValidacaoException(
                    "As consultas têm duração fixa de 1 hora e devem começar em hora cheia (ex.: 08:00)");
        }
    }
}
