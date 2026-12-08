package br.edu.ifsp.labreserva.dto;

/** Laboratório e o total de reservas (para o ranking dos mais usados). */
public class LabUsoDTO {

    private final String laboratorio;
    private final int reservas;

    public LabUsoDTO(String laboratorio, int reservas) {
        this.laboratorio = laboratorio;
        this.reservas = reservas;
    }

    public String getLaboratorio() { return laboratorio; }
    public int getReservas() { return reservas; }
}
