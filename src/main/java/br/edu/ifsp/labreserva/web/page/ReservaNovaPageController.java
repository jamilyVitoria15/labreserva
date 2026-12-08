package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.AplicacaoException;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.RecursoNaoEncontradoException;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.validator.ReservaValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Page Controller de /reservas/nova.
 * PRG (W03): erro de validação volta ao formulário por forward, com mensagens e campos preenchidos;
 * sucesso responde com redirect e uma mensagem de confirmação exibida uma única vez.
 */
@WebServlet("/reservas/nova")
public class ReservaNovaPageController extends HttpServlet {

    private final LaboratorioService laboratorios = new LaboratorioServiceImpl();
    private final ReservaService reservas = new ReservaServiceImpl();
    private final ReservaValidator validator = new ReservaValidator();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        preparar(req, new Reserva(), false, 2);
        Paginas.encaminhar(req, res, "reserva-nova");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Usuario usuario = Paginas.usuarioDaSessao(req);
        List<String> erros = new ArrayList<>();
        Reserva formulario = lerFormulario(req, erros);
        boolean recorrente = "1".equals(req.getParameter("recorrente"));
        int semanas = Paginas.lerInt(req.getParameter("semanas"), 2);

        if (erros.isEmpty()) {
            erros.addAll(validar(formulario));
        }
        if (erros.isEmpty()) {
            try {
                String mensagem = recorrente
                        ? criarRecorrente(usuario, formulario, semanas)
                        : criarAvulsa(usuario, formulario);
                Paginas.redirecionar(req, res, "/minhas-reservas", mensagem);
                return;
            } catch (AplicacaoException e) {
                erros.addAll(Paginas.mensagens(e));
            }
        }
        req.setAttribute("erros", erros);
        preparar(req, formulario, recorrente, semanas);
        Paginas.encaminhar(req, res, "reserva-nova");
    }

    private String criarAvulsa(Usuario usuario, Reserva formulario) {
        Reserva criada = reservas.reservar(usuario, formulario);
        return criada.getStatus() == StatusReserva.PENDENTE
                ? "Reserva solicitada! Ela aguarda a aprovação do administrador."
                : "Reserva confirmada!";
    }

    private String criarRecorrente(Usuario usuario, Reserva formulario, int semanas) {
        List<Reserva> criadas = reservas.reservarRecorrente(usuario, formulario, semanas);
        return criadas.size() + " reservas confirmadas, uma por semana.";
    }

    /** Todas as mensagens de erro de uma vez (W02), inclusive capacidade e laboratório inativo. */
    private List<String> validar(Reserva formulario) {
        List<String> erros = new ArrayList<>();
        if (formulario.getLaboratorioId() <= 0) {
            erros.add("Selecione um laboratório.");
            erros.addAll(validator.validar(formulario));
            return erros;
        }
        Laboratorio laboratorio = null;
        try {
            laboratorio = laboratorios.buscar(formulario.getLaboratorioId());
        } catch (RecursoNaoEncontradoException e) {
            // o validator informa "Laboratório não encontrado."
        }
        erros.addAll(validator.validar(formulario, laboratorio));
        return erros;
    }

    private Reserva lerFormulario(HttpServletRequest req, List<String> erros) {
        Reserva reserva = new Reserva();
        reserva.setLaboratorioId(Paginas.lerInt(req.getParameter("laboratorioId"), 0));
        reserva.setParticipantes(Paginas.lerInt(req.getParameter("participantes"), 0));
        reserva.setFinalidade(req.getParameter("finalidade"));
        String data = req.getParameter("data");
        if (data != null && !data.isBlank()) {
            try {
                reserva.setData(LocalDate.parse(data));
            } catch (DateTimeParseException e) {
                erros.add("Informe uma data válida.");
            }
        }
        reserva.setHoraInicio(lerHora(req.getParameter("horaInicio"), "de início", erros));
        reserva.setHoraFim(lerHora(req.getParameter("horaFim"), "de fim", erros));
        return reserva;
    }

    private LocalTime lerHora(String texto, String qual, List<String> erros) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(texto);
        } catch (DateTimeParseException e) {
            erros.add("Informe uma hora " + qual + " válida.");
            return null;
        }
    }

    private void preparar(HttpServletRequest req, Reserva formulario, boolean recorrente, int semanas) {
        req.setAttribute("laboratorios", laboratorios.listarAtivos());
        req.setAttribute("formReserva", formulario);
        req.setAttribute("recorrente", recorrente);
        req.setAttribute("semanas", semanas);
    }
}
