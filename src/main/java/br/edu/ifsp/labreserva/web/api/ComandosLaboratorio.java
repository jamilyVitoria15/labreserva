package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.LaboratorioEntradaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;

/** A01: /api/laboratorios (listar, cadastrar e atualizar). */
final class ComandosLaboratorio {

    private ComandosLaboratorio() {
    }

    static void registrar(Roteador roteador) {
        LaboratorioService laboratorios = new LaboratorioServiceImpl();

        roteador.registrar("GET", "/laboratorios",
                ctx -> RespostaApi.ok(Montador.laboratoriosParaDTO(laboratorios.listar())));

        roteador.registrar("POST", "/laboratorios", ctx -> {
            Laboratorio novo = Montador.paraEntidade(ctx.corpo(LaboratorioEntradaDTO.class));
            return RespostaApi.criado(Montador.paraDTO(laboratorios.cadastrar(ctx.usuario(), novo)));
        });

        roteador.registrar("PUT", "/laboratorios/{id}", ctx -> {
            Laboratorio lab = Montador.paraEntidade(ctx.corpo(LaboratorioEntradaDTO.class));
            lab.setId(ctx.idDaRota("id"));
            return RespostaApi.ok(Montador.paraDTO(laboratorios.atualizar(ctx.usuario(), lab)));
        });
    }
}
