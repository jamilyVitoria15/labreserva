package br.edu.ifsp.labreserva.web.api;

import br.edu.ifsp.labreserva.dto.LoginEntradaDTO;
import br.edu.ifsp.labreserva.dto.Montador;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.service.CredenciaisInvalidasException;

/** A01: /api/auth/login, /api/auth/logout e /api/auth/me. */
final class ComandosAuth {

    private ComandosAuth() {
    }

    static void registrar(Roteador roteador) {
        AuthService auth = new AuthServiceImpl();

        roteador.registrar("POST", "/auth/login", ctx -> {
            LoginEntradaDTO entrada = ctx.corpo(LoginEntradaDTO.class);
            Usuario usuario = auth.autenticar(entrada.getEmail(), entrada.getSenha());
            ctx.iniciarSessao(usuario);
            return RespostaApi.ok(Montador.paraDTO(usuario));
        });

        roteador.registrar("POST", "/auth/logout", ctx -> {
            ctx.encerrarSessao();
            return RespostaApi.semConteudo();
        });

        roteador.registrar("GET", "/auth/me", ctx -> {
            Usuario usuario = ctx.usuario();
            if (usuario == null) {
                throw new CredenciaisInvalidasException("Autenticação necessária.");
            }
            return RespostaApi.ok(Montador.paraDTO(usuario));
        });
    }
}
