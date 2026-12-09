package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.dto.ReservaEntradaDTO;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;

/** A01: /api/reservas (listar, criar, recorrentes, cancelar, aprovar e recusar). */
final class ComandosReserva {

    private ComandosReserva() {
    }

    static void registrar(Roteador roteador) {
        ReservaService reservas = new ReservaServiceImpl();

        roteador.registrar("GET", "/reservas", ctx -> {
            StatusReserva status = lerStatus(ctx.parametro("status"));
            Integer laboratorio = lerInteiro(ctx.parametro("lab"), "lab");
            return RespostaApi.ok(Montador.reservasParaDTO(
                    reservas.listarReservas(ctx.usuario(), status, laboratorio)));
        });

        roteador.registrar("POST", "/reservas", ctx -> {
            Reserva pedido = Montador.paraEntidade(ctx.corpo(ReservaEntradaDTO.class));
            return RespostaApi.criado(Montador.paraDTO(reservas.reservar(ctx.usuario(), pedido)));
        });

        roteador.registrar("POST", "/reservas/recorrentes", ctx -> {
            ReservaEntradaDTO entrada = ctx.corpo(ReservaEntradaDTO.class);
            return RespostaApi.criado(Montador.reservasParaDTO(
                    reservas.reservarRecorrente(ctx.usuario(), Montador.paraEntidade(entrada), entrada.getSemanas())));
        });

        roteador.registrar("DELETE", "/reservas/{id}", ctx -> {
            reservas.cancelar(ctx.usuario(), ctx.idDaRota("id"));
            return RespostaApi.semConteudo();
        });

        roteador.registrar("PATCH", "/reservas/{id}/aprovar", ctx -> {
            reservas.aprovar(ctx.usuario(), ctx.idDaRota("id"));
            return RespostaApi.semConteudo();
        });

        roteador.registrar("PATCH", "/reservas/{id}/recusar", ctx -> {
            reservas.recusar(ctx.usuario(), ctx.idDaRota("id"));
            return RespostaApi.semConteudo();
        });
    }

    private static StatusReserva lerStatus(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return StatusReserva.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException("Status inválido: use PENDENTE, CONFIRMADA, RECUSADA ou CANCELADA.");
        }
    }

    private static Integer lerInteiro(String texto, String nome) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(texto.trim());
        } catch (NumberFormatException e) {
            throw new DadosInvalidosException("O parâmetro '" + nome + "' deve ser um número.");
        }
    }
}
