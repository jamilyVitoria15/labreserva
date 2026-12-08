package br.edu.ifsp.labreserva.web.page;

import br.edu.ifsp.labreserva.model.Laboratorio;
import br.edu.ifsp.labreserva.model.Reserva;
import br.edu.ifsp.labreserva.model.enums.StatusReserva;
import br.edu.ifsp.labreserva.service.LaboratorioService;
import br.edu.ifsp.labreserva.service.LaboratorioServiceImpl;
import br.edu.ifsp.labreserva.service.ReservaService;
import br.edu.ifsp.labreserva.service.ReservaServiceImpl;
import br.edu.ifsp.labreserva.web.Cookies;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Page Controller de /agenda: grade da semana (dias x horas) de um laboratório.
 * Sem o parâmetro "lab", reabre o último laboratório consultado, guardado em cookie (S05).
 */
@WebServlet("/agenda")
public class AgendaPageController extends HttpServlet {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("EEE dd/MM", Locale.forLanguageTag("pt-BR"));
    private static final int PRIMEIRA_HORA = 7;
    private static final int ULTIMA_HORA = 22;   // a última linha é 22:00 (a reserva termina às 23:00)
    private static final int DIAS_UTEIS = 5;

    private final LaboratorioService laboratorios = new LaboratorioServiceImpl();
    private final ReservaService reservas = new ReservaServiceImpl();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        List<Laboratorio> ativos = laboratorios.listarAtivos();
        req.setAttribute("laboratorios", ativos);
        if (!ativos.isEmpty()) {
            Laboratorio escolhido = escolher(req, ativos);
            Cookies.gravarUltimoLab(req, res, escolhido.getId());

            LocalDate inicio = inicioDaSemana(req.getParameter("semana"));
            List<Reserva> agenda = reservas.agenda(escolhido.getId(), inicio, inicio.plusDays(DIAS_UTEIS - 1));

            req.setAttribute("laboratorio", escolhido);
            req.setAttribute("inicioSemana", inicio.toString());
            req.setAttribute("semanaAnterior", inicio.minusWeeks(1).toString());
            req.setAttribute("proximaSemana", inicio.plusWeeks(1).toString());
            req.setAttribute("dias", montarDias(inicio));
            req.setAttribute("linhas", montarLinhas(inicio, agenda));
        }
        Paginas.encaminhar(req, res, "agenda");
    }

    /** Ordem de escolha: parâmetro da URL, depois o cookie, depois o primeiro ativo. */
    private Laboratorio escolher(HttpServletRequest req, List<Laboratorio> ativos) {
        int pedido = Paginas.lerInt(req.getParameter("lab"), 0);
        Integer lembrado = Cookies.lerUltimoLab(req);
        for (Laboratorio lab : ativos) {
            if (lab.getId() == pedido) {
                return lab;
            }
        }
        for (Laboratorio lab : ativos) {
            if (lembrado != null && lab.getId().equals(lembrado)) {
                return lab;
            }
        }
        return ativos.get(0);
    }

    /** Segunda-feira da semana pedida (ou da semana atual, se o parâmetro faltar ou for inválido). */
    private LocalDate inicioDaSemana(String texto) {
        LocalDate base;
        try {
            base = texto == null ? LocalDate.now() : LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            base = LocalDate.now();
        }
        return base.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private List<String> montarDias(LocalDate inicio) {
        List<String> dias = new ArrayList<>();
        for (int i = 0; i < DIAS_UTEIS; i++) {
            dias.add(inicio.plusDays(i).format(DIA));
        }
        return dias;
    }

    /** Uma linha por hora; cada linha tem a hora e a situação (LIVRE, PENDENTE, CONFIRMADA) de cada dia. */
    private List<Map<String, Object>> montarLinhas(LocalDate inicio, List<Reserva> agenda) {
        List<Map<String, Object>> linhas = new ArrayList<>();
        for (int hora = PRIMEIRA_HORA; hora <= ULTIMA_HORA; hora++) {
            List<String> celulas = new ArrayList<>();
            for (int i = 0; i < DIAS_UTEIS; i++) {
                celulas.add(situacao(agenda, inicio.plusDays(i), LocalTime.of(hora, 0)));
            }
            Map<String, Object> linha = new LinkedHashMap<>();
            linha.put("hora", String.format("%02d:00", hora));
            linha.put("celulas", celulas);
            linhas.add(linha);
        }
        return linhas;
    }

    private String situacao(List<Reserva> agenda, LocalDate dia, LocalTime hora) {
        String situacao = "LIVRE";
        for (Reserva r : agenda) {
            boolean ocupa = r.getData().equals(dia)
                    && !hora.isBefore(r.getHoraInicio()) && hora.isBefore(r.getHoraFim());
            if (ocupa) {
                if (r.getStatus() == StatusReserva.CONFIRMADA) {
                    return "CONFIRMADA";
                }
                situacao = "PENDENTE";
            }
        }
        return situacao;
    }
}
