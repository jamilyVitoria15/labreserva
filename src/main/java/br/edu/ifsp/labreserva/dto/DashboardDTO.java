package br.edu.ifsp.labreserva.dto;

import java.util.List;
import java.util.Map;

/** D02: o dashboard inteiro num único objeto. */
public class DashboardDTO {

    private final List<OcupacaoLabDTO> ocupacaoSemana;
    private final Map<String, Integer> reservasPorStatus;
    private final List<LabUsoDTO> laboratoriosMaisUsados;
    private final String horarioMaiorProcura;
    private final int usuariosOnline;

    public DashboardDTO(List<OcupacaoLabDTO> ocupacaoSemana, Map<String, Integer> reservasPorStatus,
                        List<LabUsoDTO> laboratoriosMaisUsados, String horarioMaiorProcura, int usuariosOnline) {
        this.ocupacaoSemana = ocupacaoSemana;
        this.reservasPorStatus = reservasPorStatus;
        this.laboratoriosMaisUsados = laboratoriosMaisUsados;
        this.horarioMaiorProcura = horarioMaiorProcura;
        this.usuariosOnline = usuariosOnline;
    }

    public List<OcupacaoLabDTO> getOcupacaoSemana() { return ocupacaoSemana; }
    public Map<String, Integer> getReservasPorStatus() { return reservasPorStatus; }
    public List<LabUsoDTO> getLaboratoriosMaisUsados() { return laboratoriosMaisUsados; }
    public String getHorarioMaiorProcura() { return horarioMaiorProcura; }
    public int getUsuariosOnline() { return usuariosOnline; }
}
