package br.edu.ifsp.labreserva.model;

import br.edu.ifsp.labreserva.model.enums.StatusReserva;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Reserva {

    private Integer id;
    private int laboratorioId;
    private int usuarioId;
    private LocalDate data;
    private LocalTime horaInicio;
    private LocalTime horaFim;
    private int participantes;
    private String finalidade;
    private StatusReserva status;
    private LocalDateTime criadaEm;
    private String grupoRecorrencia;

    public Reserva() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getLaboratorioId() { return laboratorioId; }
    public void setLaboratorioId(int laboratorioId) { this.laboratorioId = laboratorioId; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }

    public LocalTime getHoraFim() { return horaFim; }
    public void setHoraFim(LocalTime horaFim) { this.horaFim = horaFim; }

    public int getParticipantes() { return participantes; }
    public void setParticipantes(int participantes) { this.participantes = participantes; }

    public String getFinalidade() { return finalidade; }
    public void setFinalidade(String finalidade) { this.finalidade = finalidade; }

    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }

    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }

    public String getGrupoRecorrencia() { return grupoRecorrencia; }
    public void setGrupoRecorrencia(String grupoRecorrencia) { this.grupoRecorrencia = grupoRecorrencia; }
}
