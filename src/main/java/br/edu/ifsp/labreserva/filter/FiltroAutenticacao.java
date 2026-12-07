package br.edu.ifsp.labreserva.filter;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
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
 * F02: sem usuário na sessão, as páginas redirecionam para /login e a API responde 401 em JSON.
 * O filtro NUNCA cria sessão (getSession(false)). Login e API pública ficam liberados.
 */
public class FiltroAutenticacao implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        String caminho = Rotas.caminho(req);

        if (Rotas.ehPublica(caminho) || estaAutenticado(req)) {
            chain.doFilter(request, response);
            return;
        }
        if (Rotas.ehApi(caminho)) {
            RespostasFiltro.erroJson(res, HttpServletResponse.SC_UNAUTHORIZED, "Autenticação necessária.");
        } else {
            res.sendRedirect(req.getContextPath() + "/login");
        }
    }

    private boolean estaAutenticado(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao != null && sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO) != null;
    }
}
