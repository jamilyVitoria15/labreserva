package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.CredenciaisInvalidasException;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.service.DashboardServiceImpl;
import br.edu.ifsp.labreserva.service.DadosInvalidosException;
import br.edu.ifsp.labreserva.service.PublicoService;
import br.edu.ifsp.labreserva.service.PublicoServiceImpl;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Único lugar que lista os endpoints da API. Para criar um endpoint novo, escreva um Comando
 * e registre uma linha aqui; o ApiFrontController e o Roteador não mudam.
 */
final class RegistroDeComandos {

    private RegistroDeComandos() {
    }

    static void registrar(Roteador roteador) {
        // GET /api/sessao: quem está logado (útil para testar autenticação e o 401)
        roteador.registrar("GET", "/sessao", ctx -> {
            Usuario usuario = ctx.usuario();
            if (usuario == null) {
                throw new CredenciaisInvalidasException("Autenticação necessária.");
            }
            Map<String, Object> dados = new LinkedHashMap<>();
            dados.put("id", usuario.getId());
            dados.put("nome", usuario.getNome());
            dados.put("perfil", usuario.getPerfil());
            return RespostaApi.ok(dados);
        });

        // D02: GET /api/dashboard (ADMIN; o FiltroAutorizacao já barra os demais com 403)
        DashboardService dashboard = new DashboardServiceImpl();
        roteador.registrar("GET", "/dashboard",
                ctx -> RespostaApi.ok(dashboard.montar(ctx.usuario(), ctx.usuariosOnline())));

        // D03: GET /api/publico/agenda?lab=LAB-01&data=2026-12-15 (sem login, só faixas ocupadas)
        PublicoService publico = new PublicoServiceImpl();
        roteador.registrar("GET", "/publico/agenda", ctx -> {
            String data = ctx.parametro("data");
            try {
                return RespostaApi.ok(publico.agendaDaSemana(ctx.parametro("lab"),
                        data == null || data.isBlank() ? null : LocalDate.parse(data)));
            } catch (DateTimeParseException e) {
                throw new DadosInvalidosException("Data inválida: use o formato AAAA-MM-DD.");
            }
        });

        // A01: demais endpoints da tabela 5.2, um grupo por recurso
        ComandosAuth.registrar(roteador);
        ComandosLaboratorio.registrar(roteador);
        ComandosReserva.registrar(roteador);
    }
}
