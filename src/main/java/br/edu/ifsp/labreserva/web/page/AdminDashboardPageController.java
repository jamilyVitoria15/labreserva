package br.edu.ifsp.labreserva.web.page;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/** Page Controller de /admin/dashboard (o conteúdo vem na entrega final, D02). */
@WebServlet("/admin/dashboard")
public class AdminDashboardPageController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Paginas.encaminhar(req, res, "admin-dashboard");
    }
}
