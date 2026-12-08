package br.edu.ifsp.labreserva.dto;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;

import java.util.List;

/**
 * D04: único ponto de conversão entre entidades e DTOs. Os Commands e as JSPs não convertem nada;
 * só chamam esta classe.
 */
public final class Montador {

    private Montador() {
    }

    public static UsuarioDTO paraDTO(Usuario u) {
        return new UsuarioDTO(u.getId(), u.getNome(), u.getPerfil());
    }

    public static LaboratorioDTO paraDTO(Laboratorio l) {
        return new LaboratorioDTO(l.getId(), l.getCodigo(), l.getNome(), l.getCapacidade(), l.getRecursos(), l.isAtivo());
    }

    public static ReservaDTO paraDTO(Reserva r) {
        return new ReservaDTO(r.getId(), r.getLaboratorioId(), r.getUsuarioId(), r.getData(), r.getHoraInicio(),
                r.getHoraFim(), r.getParticipantes(), r.getFinalidade(), r.getStatus(), r.getGrupoRecorrencia());
    }

    public static List<ReservaDTO> reservasParaDTO(List<Reserva> reservas) {
        return reservas.stream().map(Montador::paraDTO).toList();
    }

    public static List<LaboratorioDTO> laboratoriosParaDTO(List<Laboratorio> laboratorios) {
        return laboratorios.stream().map(Montador::paraDTO).toList();
    }

    public static FaixaOcupadaDTO paraFaixa(Reserva r) {
        return new FaixaOcupadaDTO(r.getData(), r.getHoraInicio(), r.getHoraFim());
    }

    /** Entrada -> entidade nova (id nulo). */
    public static Laboratorio paraEntidade(LaboratorioEntradaDTO d) {
        Laboratorio lab = new Laboratorio();
        lab.setCodigo(d.getCodigo() == null ? "" : d.getCodigo().trim().toUpperCase());
        lab.setNome(d.getNome());
        lab.setCapacidade(d.getCapacidade());
        lab.setRecursos(d.getRecursos());
        lab.setAtivo(d.getAtivo() == null || d.getAtivo());
        return lab;
    }

    public static Reserva paraEntidade(ReservaEntradaDTO d) {
        Reserva r = new Reserva();
        r.setLaboratorioId(d.getLaboratorioId());
        r.setData(d.getData());
        r.setHoraInicio(d.getHoraInicio());
        r.setHoraFim(d.getHoraFim());
        r.setParticipantes(d.getParticipantes());
        r.setFinalidade(d.getFinalidade());
        return r;
    }
}
