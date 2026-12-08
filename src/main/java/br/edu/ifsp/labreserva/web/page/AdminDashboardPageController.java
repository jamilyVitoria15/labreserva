package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.listener.AplicacaoListener;
import br.edu.ifsp.labreserva.service.DashboardService;
import br.edu.ifsp.labreserva.service.DashboardServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

/** Page Controller de /admin/dashboard (D02): o acesso de ADMIN é garantido pelo FiltroAutorizacao. */
@WebServlet("/admin/dashboard")
public class AdminDashboardPageController extends HttpServlet {

    private final DashboardService dashboard = new DashboardServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Object contador = getServletContext().getAttribute(AplicacaoListener.USUARIOS_ONLINE);
        int online = contador instanceof AtomicInteger n ? n.get() : 0;
        req.setAttribute("dashboard", dashboard.montar(Paginas.usuarioDaSessao(req), online));
        Paginas.encaminhar(req, res, "admin-dashboard");
    }
}
