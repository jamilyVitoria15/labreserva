package br.edu.ifsp.labreserva.listener;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * F06: na subida, testa o acesso ao banco e registra o resultado; no encerramento, registra a parada.
 * Também cria o contador de usuários on-line usado pelo SessoesListener e pelo dashboard.
 */
public class AplicacaoListener implements ServletContextListener {

    public static final String USUARIOS_ONLINE = "usuariosOnline";

    @Override
    public void contextInitialized(ServletContextEvent evento) {
        ServletContext contexto = evento.getServletContext();
        contexto.setAttribute(USUARIOS_ONLINE, new AtomicInteger(0));
        try (Connection con = ConnectionFactory.obter()) {
            contexto.log("[LabReserva] Aplicação iniciada. Acesso ao banco: OK ("
                    + con.getMetaData().getURL() + ")");
        } catch (SQLException e) {
            contexto.log("[LabReserva] Aplicação iniciada. Acesso ao banco: FALHOU - " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent evento) {
        evento.getServletContext().log("[LabReserva] Aplicação encerrada.");
    }
}
