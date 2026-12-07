package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.dto.UsuarioLogado;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionAttributeListener;
import jakarta.servlet.http.HttpSessionBindingEvent;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * F06: mantém a contagem de usuários on-line (exibida no dashboard).
 * Conta só sessões AUTENTICADAS: +1 quando o usuário entra na sessão (login) e -1 quando a sessão
 * termina (logout ou expiração) com o usuário ainda nela. Sessões anônimas (ex.: criadas por uma JSP
 * da tela de login) não entram na conta.
 */
public class SessoesListener implements HttpSessionListener, HttpSessionAttributeListener {

    @Override
    public void attributeAdded(HttpSessionBindingEvent evento) {
        if (UsuarioLogado.ATRIBUTO_SESSAO.equals(evento.getName())) {
            contador(evento.getSession()).incrementAndGet();
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent evento) {
        HttpSession sessao = evento.getSession();
        if (sessao.getAttribute(UsuarioLogado.ATRIBUTO_SESSAO) != null) {
            contador(sessao).decrementAndGet();
        }
    }

    private AtomicInteger contador(HttpSession sessao) {
        ServletContext contexto = sessao.getServletContext();
        Object atual = contexto.getAttribute(AplicacaoListener.USUARIOS_ONLINE);
        if (atual instanceof AtomicInteger contador) {
            return contador;
        }
        AtomicInteger novo = new AtomicInteger(0);
        contexto.setAttribute(AplicacaoListener.USUARIOS_ONLINE, novo);
        return novo;
    }
}
