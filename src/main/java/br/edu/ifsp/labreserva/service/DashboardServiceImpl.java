package br.edu.ifsp.labreserva.service;

import br.edu.ifsp.labreserva.dao.ConnectionFactory;
import br.edu.ifsp.labreserva.dao.RelatorioDAO;
import br.edu.ifsp.labreserva.dto.DashboardDTO;
import br.edu.ifsp.labreserva.dto.LabUsoDTO;
import br.edu.ifsp.labreserva.dto.OcupacaoLabDTO;
import br.edu.ifsp.labreserva.model.Usuario;
import br.edu.ifsp.labreserva.model.enums.Perfil;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** D02: os totais vêm de consultas GROUP BY (RelatorioDAO); aqui só se calcula a porcentagem. */
public class DashboardServiceImpl implements DashboardService {

    /** Segunda a sexta, das 07:00 às 23:00: 5 x 16 horas por laboratório. */
    private static final double HORAS_SEMANAIS = 80.0;

    private final Clock relogio;

    public DashboardServiceImpl() {
        this(Clock.systemDefaultZone());
    }

    public DashboardServiceImpl(Clock relogio) {
        this.relogio = relogio;
    }

    @Override
    public DashboardDTO montar(Usuario admin, int usuariosOnline) {
        if (admin == null || admin.getPerfil() != Perfil.ADMIN) {
            throw new AcessoNegadoException("Apenas administradores podem ver o dashboard.");
        }
        LocalDate segunda = LocalDate.now(relogio).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        try (Connection con = ConnectionFactory.obter()) {
            RelatorioDAO dao = new RelatorioDAO(con);

            List<OcupacaoLabDTO> ocupacao = new ArrayList<>();
            for (Map.Entry<String, Double> e : dao.horasOcupadasPorLaboratorio(segunda, segunda.plusDays(4)).entrySet()) {
                double percentual = Math.round(e.getValue() / HORAS_SEMANAIS * 1000.0) / 10.0;
                ocupacao.add(new OcupacaoLabDTO(e.getKey(), percentual));
            }
            List<LabUsoDTO> maisUsados = new ArrayList<>();
            for (Map.Entry<String, Integer> e : dao.laboratoriosMaisUsados(3).entrySet()) {
                maisUsados.add(new LabUsoDTO(e.getKey(), e.getValue()));
            }
            Integer hora = dao.horaDeMaiorProcura();
            String horario = hora == null ? "-" : String.format("%02d:00", hora);

            return new DashboardDTO(ocupacao, dao.contarPorStatus(), maisUsados, horario, usuariosOnline);
        } catch (SQLException e) {
            throw new ErroPersistenciaException("Erro ao acessar o banco de dados.", e);
        }
    }
}
