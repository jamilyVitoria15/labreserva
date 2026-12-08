package br.edu.ifsp.labreserva.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/** Entrada JSON de POST /api/reservas e /api/reservas/recorrentes (semanas só na recorrente). */
public class ReservaEntradaDTO {

    private int laboratorioId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int participantes;
    private String finalidade;
    private int semanas;

    public int getLaboratorioId() { return laboratorioId; }
    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public int getParticipantes() { return participantes; }
    public String getFinalidade() { return finalidade; }
    public int getSemanas() { return semanas; }
}
