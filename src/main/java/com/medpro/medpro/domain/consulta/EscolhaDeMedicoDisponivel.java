package com.medpro.medpro.domain.consulta;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.medico.Medico;
import com.medpro.medpro.domain.medico.MedicoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Regra: quando o médico não for informado, o sistema escolhe aleatoriamente
 * um médico ativo e disponível naquela data/hora.
 */
@Component
public class EscolhaDeMedicoDisponivel {

    private final MedicoRepository medicoRepository;

    public EscolhaDeMedicoDisponivel(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    public Medico escolher(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() != null) {
            return medicoRepository.findById(dados.idMedico())
                    .orElseThrow(() -> new EntityNotFoundException("Médico não encontrado"));
        }

        var medico = medicoRepository.escolherMedicoAleatorioLivreNaData(dados.data());
        if (medico == null) {
            throw new ValidacaoException("Não existe médico disponível nessa data/hora");
        }
        return medico;
    }
}
