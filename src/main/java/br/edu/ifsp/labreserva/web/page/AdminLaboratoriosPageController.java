package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.validator.LaboratorioValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Page Controller de /admin/laboratorios: cadastro, edição e ativação (PRG em W03). */
@WebServlet("/admin/laboratorios")
public class AdminLaboratoriosPageController extends HttpServlet {

    private final LaboratorioService laboratorios = new LaboratorioServiceImpl();
    private final LaboratorioValidator validator = new LaboratorioValidator();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Laboratorio formulario = new Laboratorio();
        formulario.setAtivo(true);
        int editar = Paginas.lerInt(req.getParameter("editar"), 0);
        if (editar > 0) {
            try {
                formulario = laboratorios.buscar(editar);
            } catch (AplicacaoException e) {
                req.setAttribute("erros", List.of(e.getMessage()));
            }
        }
        preparar(req, formulario);
        Paginas.encaminhar(req, res, "admin-laboratorios");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Usuario admin = Paginas.usuarioDaSessao(req);
        Laboratorio formulario = lerFormulario(req);
        List<String> erros = new ArrayList<>(validator.validar(formulario));
        if (erros.isEmpty()) {
            try {
                Laboratorio salvo = formulario.getId() == null
                        ? laboratorios.cadastrar(admin, formulario)
                        : laboratorios.atualizar(admin, formulario);
                Paginas.redirecionar(req, res, "/admin/laboratorios",
                        "Laboratório " + salvo.getCodigo() + " salvo com sucesso.");
                return;
            } catch (AplicacaoException e) {
                erros.addAll(Paginas.mensagens(e));
            }
        }
        req.setAttribute("erros", erros);
        preparar(req, formulario);
        Paginas.encaminhar(req, res, "admin-laboratorios");
    }

    private Laboratorio lerFormulario(HttpServletRequest req) {
        Laboratorio lab = new Laboratorio();
        int id = Paginas.lerInt(req.getParameter("id"), 0);
        lab.setId(id > 0 ? id : null);
        String codigo = req.getParameter("codigo");
        lab.setCodigo(codigo == null ? "" : codigo.trim().toUpperCase());
        lab.setNome(req.getParameter("nome"));
        lab.setCapacidade(Paginas.lerInt(req.getParameter("capacidade"), 0));
        lab.setRecursos(req.getParameter("recursos"));
        lab.setAtivo("1".equals(req.getParameter("ativo")));
        return lab;
    }

    private void preparar(HttpServletRequest req, Laboratorio formulario) {
        req.setAttribute("laboratorios", laboratorios.listar());
        req.setAttribute("formLab", formulario);
    }
}
