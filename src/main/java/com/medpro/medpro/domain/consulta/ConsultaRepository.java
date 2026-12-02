package com.medpro.medpro.domain.consulta;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {

    boolean existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(Long idMedico, LocalDateTime data);

    boolean existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(Long idPaciente,
                                                                         LocalDateTime inicio,
                                                                         LocalDateTime fim);

    @EntityGraph(attributePaths = {"medico", "paciente"})
    Page<Consulta> findAllBy(Pageable paginacao);
}
