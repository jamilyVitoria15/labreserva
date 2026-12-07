package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
import br.edu.ifsp.labreserva.model.enums.Perfil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * F03: /admin/* e as rotas administrativas da API exigem perfil ADMIN; senão, 403.
 * Nas páginas, o 403 cai na página de erro do web.xml (W06); na API, vira JSON.
 */
public class FiltroAutorizacao implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String caminho = Rotas.caminho(req);

        if (!Rotas.ehAdministrativa(req.getMethod(), caminho) || ehAdmin(req)) {
            chain.doFilter(request, response);
            return;
        }
        if (Rotas.ehApi(caminho)) {
            RespostasFiltro.erroJson(res, HttpServletResponse.SC_FORBIDDEN,
                    "Acesso restrito a administradores.");
        } else {
            res.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    private boolean ehAdmin(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        Object atributo = sessao == null ? null : sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO);
        return atributo instanceof UsuarioLogado usuario && usuario.getPerfil() == Perfil.ADMIN;
    }
}
