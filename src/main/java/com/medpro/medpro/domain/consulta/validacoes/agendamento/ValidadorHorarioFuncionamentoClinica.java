package com.medpro.medpro.domain.consulta.validacoes.agendamento;

import com.medpro.medpro.domain.ValidacaoException;
import com.medpro.medpro.domain.consulta.Consulta;
import com.medpro.medpro.domain.consulta.DadosAgendamentoConsulta;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Regra: a clínica funciona de segunda a sábado, das 07:00 às 19:00.
 * Como a consulta dura 1 hora, o último horário de início é 18:00.
 */
@Component
public class ValidadorHorarioFuncionamentoClinica implements ValidadorAgendamentoDeConsulta {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(19, 0);

    @Override
    public void validar(DadosAgendamentoConsulta dados) {
        var data = dados.data();
        var domingo = data.getDayOfWeek() == DayOfWeek.SUNDAY;
        var inicio = data.toLocalTime();
        var fim = data.plus(Consulta.DURACAO);

        var antesDaAbertura = inicio.isBefore(ABERTURA);
        var terminaDepoisDoFechamento = !fim.toLocalDate().equals(data.toLocalDate())
                || fim.toLocalTime().isAfter(FECHAMENTO);

        if (domingo || antesDaAbertura || terminaDepoisDoFechamento) {
            throw new ValidacaoException(
                    "Consulta fora do horário de funcionamento da clínica (segunda a sábado, das 07:00 às 19:00)");
        }
    }
}
