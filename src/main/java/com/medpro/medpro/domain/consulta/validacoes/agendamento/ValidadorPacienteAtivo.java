package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import com.medpro.medpro.domain.paciente.PacienteRepository;
import org.springframework.stereotype.Component;

/**
 * Regra: paciente inativo não pode ter consulta agendada.
 */
@Component
public class ValidadorPacienteAtivo implements ValidadorAgendamentoDeConsulta {

    private final PacienteRepository repository;

    public ValidadorPacienteAtivo(PacienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var ativo = repository.findAtivoById(dados.idPaciente());
        if (!Boolean.TRUE.equals(ativo)) {
            throw new ValidacaoException("Consulta não pode ser agendada com paciente inativo");
        }
    }
}
