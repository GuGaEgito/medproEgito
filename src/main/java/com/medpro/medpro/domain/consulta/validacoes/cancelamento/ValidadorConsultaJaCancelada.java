package com.medpro.medpro.domain.consulta.validacoes.cancelamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.Consulta;
import com.medpro.medpro.domain.consulta.DadosCancelamentoConsulta;
import org.springframework.stereotype.Component;

/**
 * Regra: uma consulta já cancelada não pode ser cancelada de novo.
 */
@Component
public class ValidadorConsultaJaCancelada implements ValidadorCancelamentoDeConsulta {

    @Override
    public void validar(Consulta consulta, DadosCancelamentoConsulta dados) {
        if (consulta.isCancelada()) {
            throw new ValidacaoException("Essa consulta já foi cancelada");
        }
    }
}
