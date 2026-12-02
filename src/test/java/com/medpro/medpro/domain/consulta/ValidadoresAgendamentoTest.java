package com.medpro.medpro.domain.consulta;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.validacoes.agendamento.*;
import com.medpro.medpro.domain.consulta.validacoes.cancelamento.ValidadorAntecedenciaCancelamento;
import com.medpro.medpro.domain.consulta.validacoes.cancelamento.ValidadorConsultaJaCancelada;
import com.medpro.medpro.domain.medico.MedicoRepository;
import com.medpro.medpro.domain.paciente.PacienteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidadoresAgendamentoTest {

    private static LocalDateTime proxima(DayOfWeek dia, int hora, int minuto) {
        return LocalDateTime.now().plusDays(1).with(TemporalAdjusters.next(dia))
                .withHour(hora).withMinute(minuto).withSecond(0).withNano(0);
    }

    private static DadosAgendamentoConsulta dados(Long idMedico, LocalDateTime data) {
        return new DadosAgendamentoConsulta(idMedico, 1L, data);
    }

    @Test
    @DisplayName("Horário de funcionamento: segunda a sábado, 07:00 às 19:00")
    void horarioFuncionamento() {
        var v = new ValidadorHorarioFuncionamentoClinica();
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 7, 0))));
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.SATURDAY, 18, 0))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.SUNDAY, 10, 0))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 6, 0))));
        // começa 18:30 e terminaria 19:30
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 18, 30))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 19, 0))));
    }

    @Test
    @DisplayName("Duração fixa de 1 hora: só horas cheias")
    void duracao() {
        var v = new ValidadorDuracaoConsulta();
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.TUESDAY, 9, 0))));
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.TUESDAY, 9, 15))));
    }

    @Test
    @DisplayName("Antecedência mínima de 30 minutos")
    void antecedencia() {
        var v = new ValidadorHorarioAntecedencia();
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, LocalDateTime.now().plusMinutes(20))));
        assertDoesNotThrow(() -> v.validar(dados(1L, LocalDateTime.now().plusMinutes(40))));
    }

    @Test
    @DisplayName("Paciente inativo não pode agendar")
    void pacienteInativo() {
        var repo = mock(PacienteRepository.class);
        var v = new ValidadorPacienteAtivo(repo);
        when(repo.findAtivoById(1L)).thenReturn(false);
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 9, 0))));
        when(repo.findAtivoById(1L)).thenReturn(true);
        assertDoesNotThrow(() -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 9, 0))));
    }

    @Test
    @DisplayName("Médico inativo não pode agendar; sem médico informado não valida")
    void medicoInativo() {
        var repo = mock(MedicoRepository.class);
        var v = new ValidadorMedicoAtivo(repo);
        when(repo.findAtivoById(2L)).thenReturn(false);
        assertThrows(ValidacaoException.class, () -> v.validar(dados(2L, proxima(DayOfWeek.MONDAY, 9, 0))));
        assertDoesNotThrow(() -> v.validar(dados(null, proxima(DayOfWeek.MONDAY, 9, 0))));
    }

    @Test
    @DisplayName("Paciente com outra consulta no mesmo dia")
    void pacienteMesmoDia() {
        var repo = mock(ConsultaRepository.class);
        var v = new ValidadorPacienteSemOutraConsultaNoDia(repo);
        when(repo.existsByPacienteIdAndDataBetweenAndMotivoCancelamentoIsNull(anyLong(), any(), any())).thenReturn(true);
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 9, 0))));
    }

    @Test
    @DisplayName("Médico com outra consulta na mesma data/hora")
    void medicoMesmoHorario() {
        var repo = mock(ConsultaRepository.class);
        var v = new ValidadorMedicoComOutraConsultaNoMesmoHorario(repo);
        when(repo.existsByMedicoIdAndDataAndMotivoCancelamentoIsNull(anyLong(), any())).thenReturn(true);
        assertThrows(ValidacaoException.class, () -> v.validar(dados(1L, proxima(DayOfWeek.MONDAY, 9, 0))));
        assertDoesNotThrow(() -> v.validar(dados(null, proxima(DayOfWeek.MONDAY, 9, 0))));
    }

    @Test
    @DisplayName("Cancelamento: mínimo de 24 horas e não cancelar duas vezes")
    void cancelamento() {
        var antecedencia = new ValidadorAntecedenciaCancelamento();
        var jaCancelada = new ValidadorConsultaJaCancelada();
        var dadosCancelamento = new DadosCancelamentoConsulta(1L, MotivoCancelamento.OUTROS);

        var amanhaCedo = new Consulta(null, null, LocalDateTime.now().plusHours(23));
        assertThrows(ValidacaoException.class, () -> antecedencia.validar(amanhaCedo, dadosCancelamento));

        var depois = new Consulta(null, null, LocalDateTime.now().plusHours(30));
        assertDoesNotThrow(() -> antecedencia.validar(depois, dadosCancelamento));

        depois.cancelar(MotivoCancelamento.PACIENTE_DESISTIU);
        assertThrows(ValidacaoException.class, () -> jaCancelada.validar(depois, dadosCancelamento));
    }
}
