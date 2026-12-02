package com.medpro.medpro.domain.consulta;

import java.time.LocalDateTime;

public record DadosListagemConsulta(Long id, Long idPaciente, String paciente, Long idMedico, String medico,
                                    LocalDateTime data, boolean cancelada,
                                    MotivoCancelamento motivoCancelamento) {

    public DadosListagemConsulta(Consulta consulta) {
        this(consulta.getId(),
                consulta.getPaciente().getId(), consulta.getPaciente().getNome(),
                consulta.getMedico().getId(), consulta.getMedico().getNome(),
                consulta.getData(), consulta.isCancelada(), consulta.getMotivoCancelamento());
    }
}
