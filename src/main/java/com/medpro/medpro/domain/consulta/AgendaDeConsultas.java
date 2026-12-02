package com.medpro.medpro.domain.consulta;

import com.medpro.medpro.domain.consulta.validacoes.agendamento.ValidadorAgendamentoDeConsulta;
import com.medpro.medpro.domain.consulta.validacoes.cancelamento.ValidadorCancelamentoDeConsulta;
import com.medpro.medpro.domain.paciente.PacienteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Serviço de consultas. Cada regra de negócio está em uma classe própria,
 * e o Spring injeta todas elas aqui como uma lista.
 */
@Service
public class AgendaDeConsultas {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final EscolhaDeMedicoDisponivel escolhaDeMedico;
    private final List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    public AgendaDeConsultas(ConsultaRepository consultaRepository,
                             PacienteRepository pacienteRepository,
                             EscolhaDeMedicoDisponivel escolhaDeMedico,
                             List<ValidadorAgendamentoDeConsulta> validadoresAgendamento,
                             List<ValidadorCancelamentoDeConsulta> validadoresCancelamento) {
        this.consultaRepository = consultaRepository;
        this.pacienteRepository = pacienteRepository;
        this.escolhaDeMedico = escolhaDeMedico;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
    }

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        if (!pacienteRepository.existsById(dados.idPaciente())) {
            throw new EntityNotFoundException("Paciente não encontrado");
        }

        validadoresAgendamento.forEach(v -> v.validar(dados));

        var paciente = pacienteRepository.getReferenceById(dados.idPaciente());
        var medico = escolhaDeMedico.escolher(dados);

        var consulta = new Consulta(medico, paciente, dados.data());
        consultaRepository.save(consulta);

        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        var consulta = consultaRepository.findById(dados.idConsulta())
                .orElseThrow(() -> new EntityNotFoundException("Consulta não encontrada"));

        validadoresCancelamento.forEach(v -> v.validar(consulta, dados));

        consulta.cancelar(dados.motivo());
    }
}
