package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Set;

/** Page Controller de /minhas-reservas. */
@WebServlet("/minhas-reservas")
public class MinhasReservasPageController extends HttpServlet {

    private final ReservaService reservas = new ReservaServiceImpl();
    private final LaboratorioService laboratorios = new LaboratorioServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setAttribute("reservas", reservas.minhasReservas(Paginas.usuarioDaSessao(req)));
        req.setAttribute("codigosLab", Paginas.codigosPorId(laboratorios.listar()));
        req.setAttribute("cancelaveis", Set.of());   // o cancelamento entra na entrega final (L01)
        Paginas.encaminhar(req, res, "minhas-reservas");
    }
}
