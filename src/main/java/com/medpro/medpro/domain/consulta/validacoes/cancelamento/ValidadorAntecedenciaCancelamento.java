package com.medpro.medpro.domain.consulta.validacoes.cancelamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.Consulta;
import com.medpro.medpro.domain.consulta.DadosCancelamentoConsulta;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Regra: o cancelamento só é permitido com antecedência mínima de 24 horas.
 */
@Component
public class ValidadorAntecedenciaCancelamento implements ValidadorCancelamentoDeConsulta {

    private static final long ANTECEDENCIA_MINIMA_HORAS = 24;

    @Override
    public void validar(Consulta consulta, DadosCancelamentoConsulta dados) {
        var agora = LocalDateTime.now();
        var antecedencia = Duration.between(agora, consulta.getData());

        if (antecedencia.compareTo(Duration.ofHours(ANTECEDENCIA_MINIMA_HORAS)) < 0) {
            throw new ValidacaoException("A consulta só pode ser cancelada com antecedência mínima de 24 horas");
        }
    }
}
