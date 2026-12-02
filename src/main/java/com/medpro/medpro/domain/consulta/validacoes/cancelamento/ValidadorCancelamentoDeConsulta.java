package com.medpro.medpro.domain.consulta.validacoes.cancelamento;

import com.medpro.medpro.domain.consulta.Consulta;
import com.medpro.medpro.domain.consulta.DadosCancelamentoConsulta;

public interface ValidadorCancelamentoDeConsulta {

    void validar(Consulta consulta, DadosCancelamentoConsulta dados);
}
