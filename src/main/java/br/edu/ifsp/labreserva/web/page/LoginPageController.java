package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.AuthService;
import br.edu.ifsp.labreserva.service.AuthServiceImpl;
import br.edu.ifsp.labreserva.web.Cookies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/** Page Controller de /login: só traduz a requisição; a regra de autenticação está no AuthService. */
@WebServlet("/login")
public class LoginPageController extends HttpServlet {

    private final AuthService authService = new AuthServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        HttpSession sessao = req.getSession(false);
        if (sessao != null && sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO) != null) {
            res.sendRedirect(req.getContextPath() + "/agenda");
            return;
        }
        req.setAttribute("emailLembrado", Cookies.lerEmailLembrado(req));
        encaminhar(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim();
        String senha = req.getParameter("senha");
        try {
            Usuario usuario = authService.autenticar(email, senha);
            iniciarSessao(req, usuario);
            if ("1".equals(req.getParameter("lembrar"))) {
                Cookies.gravarEmailLembrado(req, res, usuario.getEmail());
            } else {
                Cookies.apagarEmailLembrado(req, res);
            }
            res.sendRedirect(req.getContextPath() + "/agenda");   // PRG: sucesso responde com redirect
        } catch (AplicacaoException e) {
            req.setAttribute("erros", List.of(e.getMessage()));    // erro volta ao formulário por forward
            req.setAttribute("emailLembrado", email);
            encaminhar(req, res);
        }
    }

    /** S03: a sessão guarda apenas id, nome e perfil (UsuarioLogado), nunca a senha. */
    private void iniciarSessao(HttpServletRequest req, Usuario usuario) {
        HttpSession sessao = req.getSession();
        req.changeSessionId();   // S02: novo identificador após o login (evita fixação de sessão)
        sessao.setAttribute(UsuarioLogado.ATRIBUTO_SESSAO, new UsuarioLogado(usuario));
    }

    private void encaminhar(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, res);
    }
}
