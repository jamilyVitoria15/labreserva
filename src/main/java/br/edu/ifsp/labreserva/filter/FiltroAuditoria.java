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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * F04: registra no console, a cada requisição, data e hora, usuário (ou anônimo),
 * método, URI, status da resposta e duração em ms. Não registra a query string
 * (ela pode conter dados sensíveis).
 */
public class FiltroAuditoria implements Filter {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        long inicio = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long duracaoMs = (System.nanoTime() - inicio) / 1_000_000;
            System.out.println(String.format("[AUDITORIA] %s | usuario=%s | %s %s | status=%d | %d ms",
                    LocalDateTime.now().format(FORMATO), identificar(req),
                    req.getMethod(), req.getRequestURI(), res.getStatus(), duracaoMs));
        }
    }

    /** Lido DEPOIS da cadeia: assim o login já aparece com o usuário recém-autenticado. */
    private String identificar(HttpServletRequest req) {
        try {
            HttpSession sessao = req.getSession(false);
            Object atributo = sessao == null ? null : sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO);
            if (atributo instanceof UsuarioLogado usuario) {
                return usuario.getId() + ":" + usuario.getNome();
            }
        } catch (IllegalStateException e) {
            // sessão invalidada durante a requisição (logout)
        }
        return "anônimo";
    }
}
