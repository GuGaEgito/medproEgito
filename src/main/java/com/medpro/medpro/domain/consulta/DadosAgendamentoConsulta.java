package com.medpro.medpro.domain.consulta;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Corpo do POST /consultas. O idMedico é opcional: sem ele, o sistema sorteia um médico disponível.
 */
public record DadosAgendamentoConsulta(
        Long idMedico,
        @NotNull Long idPaciente,
        @NotNull @Future @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm[:ss]") LocalDateTime data) {
}
