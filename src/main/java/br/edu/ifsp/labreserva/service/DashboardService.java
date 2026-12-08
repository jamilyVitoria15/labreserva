package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.model.Usuario;

/** Contrato (D02) do dashboard do administrador. */
public interface DashboardService {

    /** Monta o dashboard da semana atual. Só o administrador acessa (senão, AcessoNegadoException). */
    DashboardDTO montar(Usuario admin, int usuariosOnline);
}
