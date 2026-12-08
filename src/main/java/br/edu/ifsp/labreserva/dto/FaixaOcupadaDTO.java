package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** D03: só a faixa ocupada. Não tem nome, e-mail nem finalidade de quem reservou. */
public class FaixaOcupadaDTO {

    private final LocalDate data;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;

    public FaixaOcupadaDTO(LocalDate data, LocalTime horaInicio, LocalTime horaFim) {
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
    }

    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
}
