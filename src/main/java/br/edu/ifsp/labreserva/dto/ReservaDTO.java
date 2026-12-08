package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.time.LocalTime;

/** Saída JSON de reserva. */
public class ReservaDTO {

    private final int id;
    private final int laboratorioId;
    private final int usuarioId;
    private final LocalDate data;
    private final LocalTime horaInicio;
    private final LocalTime horaFim;
    private final int participantes;
    private final String finalidade;
    private final StatusReserva status;
    private final String grupoRecorrencia;

    public ReservaDTO(int id, int laboratorioId, int usuarioId, LocalDate data, LocalTime horaInicio,
                      LocalTime horaFim, int participantes, String finalidade, StatusReserva status,
                      String grupoRecorrencia) {
        this.id = id;
        this.laboratorioId = laboratorioId;
        this.usuarioId = usuarioId;
        this.data = data;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.participantes = participantes;
        this.finalidade = finalidade;
        this.status = status;
        this.grupoRecorrencia = grupoRecorrencia;
    }

    public int getId() { return id; }
    public int getLaboratorioId() { return laboratorioId; }
    public int getUsuarioId() { return usuarioId; }
    public LocalDate getData() { return data; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public LocalTime getHoraFim() { return horaFim; }
    public int getParticipantes() { return participantes; }
    public String getFinalidade() { return finalidade; }
    public StatusReserva getStatus() { return status; }
    public String getGrupoRecorrencia() { return grupoRecorrencia; }
}
