package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.service.UsuarioService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Page Controller de /admin/pendentes (o acesso de ADMIN é garantido pelo FiltroAutorizacao). */
@WebServlet("/admin/pendentes")
public class AdminPendentesPageController extends HttpServlet {

    private final ReservaService reservas = new ReservaServiceImpl();
    private final LaboratorioService laboratorios = new LaboratorioServiceImpl();
    private final UsuarioService usuarios = new UsuarioService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        carregar(req);
        Paginas.encaminhar(req, res, "admin-pendentes");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Usuario admin = Paginas.usuarioDaSessao(req);
        int id = Paginas.lerInt(req.getParameter("id"), 0);
        try {
            reservas.aprovar(admin, id);
            Paginas.redirecionar(req, res, "/admin/pendentes", "Reserva aprovada.");
        } catch (AplicacaoException e) {
            req.setAttribute("erros", Paginas.mensagens(e));
            carregar(req);
            Paginas.encaminhar(req, res, "admin-pendentes");
        }
    }

    private void carregar(HttpServletRequest req) {
        List<Reserva> pendentes = reservas.pendentes(Paginas.usuarioDaSessao(req));
        Set<Integer> idsUsuarios = pendentes.stream().map(Reserva::getUsuarioId).collect(Collectors.toSet());
        req.setAttribute("reservas", pendentes);
        req.setAttribute("nomesUsuarios", usuarios.nomesPorId(idsUsuarios));
        req.setAttribute("codigosLab", Paginas.codigosPorId(laboratorios.listar()));
    }
}
