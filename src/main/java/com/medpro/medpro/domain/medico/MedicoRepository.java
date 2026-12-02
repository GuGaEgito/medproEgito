package com.medpro.medpro.domain.medico;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface MedicoRepository extends JpaRepository<Medico, Long> {

    Page<Medico> findAllByAtivoTrue(Pageable paginacao);

    @Query("select m.ativo from Medico m where m.id = :id")
    Boolean findAtivoById(@Param("id") Long id);

    /**
     * Sorteia um médico ativo que não tenha consulta (não cancelada) na data/hora informada.
     */
    @Query(value = """
            select * from medicos m
            where m.ativo = true
              and m.id not in (
                  select c.medico_id from consultas c
                  where c.data = :data
                    and c.motivo_cancelamento is null
              )
            order by random()
            limit 1
            """, nativeQuery = true)
    Medico escolherMedicoAleatorioLivreNaData(@Param("data") LocalDateTime data);
}
