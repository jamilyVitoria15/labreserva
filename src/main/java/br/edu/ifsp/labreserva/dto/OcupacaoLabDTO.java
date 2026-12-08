package br.edu.ifsp.labreserva.dto;

/** Ocupação da semana de um laboratório, em porcentagem das 80 horas semanais. */
public class OcupacaoLabDTO {

    private final String laboratorio;
    private final double percentual;

    public OcupacaoLabDTO(String laboratorio, double percentual) {
        this.laboratorio = laboratorio;
        this.percentual = percentual;
    }

    public String getLaboratorio() { return laboratorio; }
    public double getPercentual() { return percentual; }
}
