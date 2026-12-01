package br.edu.ifsp.labreserva.validator;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Valida as regras de formato de uma reserva e devolve TODAS as mensagens de erro de uma vez (W02). */
public class ReservaValidator {

    private static final LocalTime ABERTURA = LocalTime.of(7, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(23, 0);
    private static final int MAX_DIAS_ANTECEDENCIA = 30;

    private final Clock relogio;

    public ReservaValidator() {
        this(Clock.systemDefaultZone());
    }

    /** Permite fixar a data "de hoje" em testes. */
    public ReservaValidator(Clock relogio) {
        this.relogio = relogio;
    }

    /** Valida apenas as regras que não dependem do laboratório. */
    public List<String> validar(Reserva reserva) {
        List<String> erros = new ArrayList<>();
        if (reserva == null) {
            erros.add("Dados da reserva não informados.");
            return erros;
        }
        validarData(reserva, erros);
        validarHorario(reserva, erros);
        validarFinalidade(reserva, erros);
        if (reserva.getParticipantes() < 1) {
            erros.add("O número de participantes deve ser de pelo menos 1.");
        }
        return erros;
    }

    /** Valida também capacidade e situação do laboratório. */
    public List<String> validar(Reserva reserva, Laboratorio laboratorio) {
        List<String> erros = validar(reserva);
        if (laboratorio == null) {
            erros.add("Laboratório não encontrado.");
            return erros;
        }
        if (!laboratorio.isAtivo()) {
            erros.add("O laboratório está inativo e não recebe reservas.");
        }
        if (reserva != null && reserva.getParticipantes() > laboratorio.getCapacidade()) {
            erros.add("O número de participantes não pode passar da capacidade do laboratório ("
                    + laboratorio.getCapacidade() + ").");
        }
        return erros;
    }

    private void validarData(Reserva r, List<String> erros) {
        LocalDate data = r.getData();
        if (data == null) {
            erros.add("A data é obrigatória.");
            return;
        }
        LocalDate hoje = LocalDate.now(relogio);
        if (!data.isAfter(hoje)) {
            erros.add("A data da reserva deve ser futura.");
        } else if (data.isAfter(hoje.plusDays(MAX_DIAS_ANTECEDENCIA))) {
            erros.add("A reserva pode ser feita com no máximo " + MAX_DIAS_ANTECEDENCIA + " dias de antecedência.");
        }
        DayOfWeek dia = data.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) {
            erros.add("O laboratório funciona apenas de segunda a sexta-feira.");
        }
    }

    private void validarHorario(Reserva r, List<String> erros) {
        LocalTime inicio = r.getHoraInicio();
        LocalTime fim = r.getHoraFim();
        if (inicio == null) {
            erros.add("A hora de início é obrigatória.");
        }
        if (fim == null) {
            erros.add("A hora de fim é obrigatória.");
        }
        if (inicio == null || fim == null) {
            return;
        }
        if (!horaCheia(inicio) || !horaCheia(fim)) {
            erros.add("Início e fim devem ser em horas cheias (ex.: 08:00).");
        }
        if (inicio.isBefore(ABERTURA) || fim.isAfter(FECHAMENTO)) {
            erros.add("O horário de funcionamento é das 07:00 às 23:00.");
        }
        if (!fim.isAfter(inicio)) {
            erros.add("A hora de fim deve ser depois da hora de início.");
        }
    }

    private void validarFinalidade(Reserva r, List<String> erros) {
        String finalidade = r.getFinalidade() == null ? "" : r.getFinalidade().trim();
        if (finalidade.length() < 5 || finalidade.length() > 200) {
            erros.add("A finalidade é obrigatória e deve ter de 5 a 200 caracteres.");
        }
    }

    private boolean horaCheia(LocalTime hora) {
        return hora.getMinute() == 0 && hora.getSecond() == 0 && hora.getNano() == 0;
    }
}
